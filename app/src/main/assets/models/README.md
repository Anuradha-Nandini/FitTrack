# On-Device Food Classification Model (LiteRT / TFLite)

FitTrack uses **LiteRT (`com.google.ai.edge.litert:litert`)** for offline on-device food image suggestions.

## How to enable neural food classification
1. Obtain a compatible image classification `.tflite` model trained on food categories (e.g., Food-101 / AIY Food V1 / custom MobileNetV3-Small exported to TFLite).
2. Place the model file here as:
   `app/src/main/assets/models/food_classifier.tflite`
3. Place the matching label list (one label per line) here as:
   `app/src/main/assets/models/labels.txt`
4. Rebuild the APK in Android Studio. `FoodClassifier.kt` automatically detects the `.tflite` file, memory-maps it via `AssetFileDescriptor`, runs center-crop + resize + RGB normalization, and returns the top-K predicted food categories for **user confirmation**.

## Behavior when no `.tflite` model is bundled
As required by the FitTrack specification, missing model files are handled gracefully:
- The app never crashes or blocks meal logging.
- `FoodClassifier.kt` runs a transparent offline **image-profile heuristic suggestion** (labeled clearly as a demo fallback, not neural inference) and always invites the user to confirm or search manually in the local food database.
- Prediction confidence is never treated as calorie accuracy.
