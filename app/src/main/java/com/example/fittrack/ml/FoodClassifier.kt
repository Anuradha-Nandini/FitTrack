package com.example.fittrack.ml

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import com.example.fittrack.data.local.FoodDao
import com.example.fittrack.domain.model.ClassificationResult
import com.example.fittrack.domain.model.FoodPrediction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.tensorflow.lite.DataType
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import kotlin.math.min

/**
 * On-device food classifier powered by LiteRT (TensorFlow Lite compatible runtime).
 *
 * Design principles (per FitTrack spec):
 * 1. The model only SUGGESTS likely food categories — it never directly measures calories.
 * 2. Model confidence is NOT nutrition accuracy.
 * 3. Users must always confirm or correct the food and enter/select the portion size.
 * 4. If `assets/models/food_classifier.tflite` is absent, the classifier degrades gracefully
 *    with a clear offline heuristic fallback notice instead of crashing or pretending exact AI output.
 */
class FoodClassifier(
    private val context: Context,
    private val foodDao: FoodDao
) {
    private companion object {
        const val MODEL_PATH = "models/food_classifier.tflite"
        const val LABELS_PATH = "models/labels.txt"
        const val TOP_K = 4
    }

    private var interpreter: Interpreter? = null
    private var labels: List<String> = emptyList()
    private var initializationAttempted = false

    val isNeuralModelAvailable: Boolean
        get() {
            ensureInitialized()
            return interpreter != null && labels.isNotEmpty()
        }

    private fun ensureInitialized() {
        if (initializationAttempted) return
        initializationAttempted = true
        runCatching {
            labels = context.assets.open(LABELS_PATH).bufferedReader().useLines { lines ->
                lines.map { it.trim() }.filter { it.isNotEmpty() }.toList()
            }
        }
        runCatching {
            val modelBuffer = loadModelFile(MODEL_PATH)
            val options = Interpreter.Options().apply {
                numThreads = 2
            }
            interpreter = Interpreter(modelBuffer, options)
        }.onFailure {
            interpreter = null
        }
    }

    private fun loadModelFile(assetPath: String): MappedByteBuffer {
        context.assets.openFd(assetPath).use { fd ->
            FileInputStream(fd.fileDescriptor).use { input ->
                val channel = input.channel
                return channel.map(
                    FileChannel.MapMode.READ_ONLY,
                    fd.startOffset,
                    fd.declaredLength
                )
            }
        }
    }

    suspend fun classifyPhoto(photoPath: String): ClassificationResult = withContext(Dispatchers.Default) {
        ensureInitialized()
        val bitmap = decodeScaledBitmap(photoPath)
            ?: return@withContext ClassificationResult(
                predictions = emptyList(),
                isNeuralModelActive = interpreter != null,
                statusMessage = "Could not read the selected photo. Please search for your food manually."
            )

        val currentInterpreter = interpreter
        if (currentInterpreter != null && labels.isNotEmpty()) {
            val neural = runCatching { runLiteRtInference(currentInterpreter, bitmap) }.getOrNull()
            if (!neural.isNullOrEmpty()) {
                return@withContext ClassificationResult(
                    predictions = enrichWithLocalFoodIds(neural),
                    isNeuralModelActive = true,
                    statusMessage = "On-device LiteRT suggestions ready. Please confirm the actual food and portion size."
                )
            }
        }

        // Graceful offline fallback when no .tflite model file is bundled yet.
        val heuristic = runOfflineVisualHeuristic(bitmap)
        ClassificationResult(
            predictions = enrichWithLocalFoodIds(heuristic),
            isNeuralModelActive = false,
            statusMessage = "No .tflite model found in assets/models/. Showing basic offline color-profile suggestions as a fallback — please confirm or search manually."
        )
    }

    private fun runLiteRtInference(interpreter: Interpreter, bitmap: Bitmap): List<FoodPrediction> {
        val inputTensor = interpreter.getInputTensor(0)
        val inputShape = inputTensor.shape() // typically [1, H, W, 3]
        val height = if (inputShape.size >= 3) inputShape[1] else 224
        val width = if (inputShape.size >= 3) inputShape[2] else 224
        val isQuantized = inputTensor.dataType() == DataType.UINT8

        val cropped = centerCropAndResize(bitmap, width, height)
        val bytesPerChannel = if (isQuantized) 1 else 4
        val inputBuffer = ByteBuffer.allocateDirect(1 * width * height * 3 * bytesPerChannel)
            .order(ByteOrder.nativeOrder())

        val pixels = IntArray(width * height)
        cropped.getPixels(pixels, 0, width, 0, 0, width, height)
        for (px in pixels) {
            val r = Color.red(px)
            val g = Color.green(px)
            val b = Color.blue(px)
            if (isQuantized) {
                inputBuffer.put(r.toByte())
                inputBuffer.put(g.toByte())
                inputBuffer.put(b.toByte())
            } else {
                // Normalized RGB [-1, 1] suitable for MobileNet-style models
                inputBuffer.putFloat((r - 127.5f) / 127.5f)
                inputBuffer.putFloat((g - 127.5f) / 127.5f)
                inputBuffer.putFloat((b - 127.5f) / 127.5f)
            }
        }
        inputBuffer.rewind()

        val outputTensor = interpreter.getOutputTensor(0)
        val numClasses = outputTensor.shape().last()
        val probabilities = FloatArray(numClasses)

        if (outputTensor.dataType() == DataType.UINT8) {
            val rawOutput = Array(1) { ByteArray(numClasses) }
            interpreter.run(inputBuffer, rawOutput)
            val quant = outputTensor.quantizationParams()
            for (i in 0 until numClasses) {
                val u = rawOutput[0][i].toInt() and 0xFF
                probabilities[i] = if (quant.scale > 0f) (u - quant.zeroPoint) * quant.scale else u / 255f
            }
        } else {
            val rawOutput = Array(1) { FloatArray(numClasses) }
            interpreter.run(inputBuffer, rawOutput)
            System.arraycopy(rawOutput[0], 0, probabilities, 0, numClasses)
        }

        return probabilities.indices
            .map { idx ->
                val label = labels.getOrElse(idx) { "Food item #$idx" }
                FoodPrediction(label = label, confidence = probabilities[idx].coerceIn(0f, 1f))
            }
            .sortedByDescending { it.confidence }
            .take(TOP_K)
    }

    /**
     * Lightweight offline color-profile heuristic used strictly when the neural model file
     * is absent. Always keeps confidence deliberately modest so users verify manually.
     */
    private fun runOfflineVisualHeuristic(bitmap: Bitmap): List<FoodPrediction> {
        val sample = centerCropAndResize(bitmap, 48, 48)
        var sumR = 0L
        var sumG = 0L
        var sumB = 0L
        var greenCount = 0
        var redCount = 0
        var yellowCount = 0
        val total = 48 * 48
        val hsv = FloatArray(3)
        for (y in 0 until 48) {
            for (x in 0 until 48) {
                val px = sample.getPixel(x, y)
                val r = Color.red(px)
                val g = Color.green(px)
                val b = Color.blue(px)
                sumR += r; sumG += g; sumB += b
                Color.RGBToHSV(r, g, b, hsv)
                val hue = hsv[0]
                val sat = hsv[1]
                if (sat > 0.25f) {
                    when {
                        hue in 70f..165f -> greenCount++
                        hue in 35f..68f -> yellowCount++
                        hue < 22f || hue > 340f -> redCount++
                    }
                }
            }
        }
        val avgBrightness = (sumR + sumG + sumB) / (3.0 * total)

        val candidates = when {
            greenCount > total * 0.22 -> listOf(
                FoodPrediction("Salad (Mixed Greens)", 0.42f),
                FoodPrediction("Broccoli (Steamed)", 0.31f),
                FoodPrediction("Spinach (Cooked)", 0.24f),
                FoodPrediction("Mixed Vegetable Sabzi", 0.19f)
            )
            redCount > total * 0.22 -> listOf(
                FoodPrediction("Apple", 0.38f),
                FoodPrediction("Tomato", 0.28f),
                FoodPrediction("Pizza", 0.24f),
                FoodPrediction("Rajma / Kidney Beans (Cooked)", 0.20f)
            )
            yellowCount > total * 0.22 -> listOf(
                FoodPrediction("Banana", 0.39f),
                FoodPrediction("Dal / Lentil Soup", 0.32f),
                FoodPrediction("Poha (Cooked)", 0.25f),
                FoodPrediction("Egg Omelette (Plain)", 0.21f)
            )
            avgBrightness > 185 -> listOf(
                FoodPrediction("White Rice (Cooked)", 0.36f),
                FoodPrediction("Idli", 0.30f),
                FoodPrediction("Yogurt (Plain)", 0.26f),
                FoodPrediction("Boiled Egg", 0.21f)
            )
            else -> listOf(
                FoodPrediction("Chapati / Roti", 0.31f),
                FoodPrediction("Chicken Breast (Cooked)", 0.26f),
                FoodPrediction("Brown Rice (Cooked)", 0.22f),
                FoodPrediction("Oatmeal (Cooked)", 0.18f)
            )
        }
        return candidates
    }

    private suspend fun enrichWithLocalFoodIds(raw: List<FoodPrediction>): List<FoodPrediction> {
        return raw.map { pred ->
            val match = foodDao.findByNameApprox(pred.label.substringBefore("(").trim()).firstOrNull()
            pred.copy(matchedFoodId = match?.id)
        }
    }

    private fun decodeScaledBitmap(path: String): Bitmap? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            val maxDim = 512
            var sampleSize = 1
            while (bounds.outWidth / sampleSize > maxDim || bounds.outHeight / sampleSize > maxDim) {
                sampleSize *= 2
            }
            BitmapFactory.decodeFile(path, BitmapFactory.Options().apply {
                inSampleSize = sampleSize
            })
        }.getOrNull()
    }

    private fun centerCropAndResize(src: Bitmap, targetW: Int, targetH: Int): Bitmap {
        val side = min(src.width, src.height)
        val x = (src.width - side) / 2
        val y = (src.height - side) / 2
        val cropped = Bitmap.createBitmap(src, x, y, side, side)
        return Bitmap.createScaledBitmap(cropped, targetW, targetH, true)
    }

    fun close() {
        runCatching { interpreter?.close() }
        interpreter = null
    }
}
