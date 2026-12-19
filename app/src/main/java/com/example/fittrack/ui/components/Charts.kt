package com.example.fittrack.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.fittrack.domain.model.ChartPoint
import com.example.fittrack.ui.theme.CarbsColor
import com.example.fittrack.ui.theme.FatColor
import com.example.fittrack.ui.theme.ProteinColor
import kotlin.math.max

/**
 * Custom Compose Canvas bar chart for weekly/monthly workout counts or durations.
 */
@Composable
fun SimpleBarChart(
    points: List<ChartPoint>,
    barColor: Color = MaterialTheme.colorScheme.primary,
    unitSuffix: String = "",
    modifier: Modifier = Modifier
) {
    val maxVal = max(1f, points.maxOfOrNull { it.value } ?: 1f)
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            if (points.isEmpty()) return@Canvas
            val count = points.size
            val slotWidth = size.width / count
            val barWidth = (slotWidth * 0.48f).coerceAtMost(32.dp.toPx())
            val chartHeight = size.height - 6.dp.toPx()

            points.forEachIndexed { idx, pt ->
                val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                // Background track
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(left, 0f),
                    size = Size(barWidth, chartHeight),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                )
                val barHeight = if (pt.value <= 0f) 0f else ((pt.value / maxVal) * chartHeight).coerceAtLeast(8.dp.toPx())
                if (barHeight > 0f) {
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(left, chartHeight - barHeight),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            points.forEach { pt ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (pt.value % 1f == 0f) "${pt.value.toInt()}$unitSuffix" else "${"%.1f".format(pt.value)}$unitSuffix",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Clip
                    )
                    Text(
                        text = pt.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Custom Compose Canvas line chart for intake trends or exercise progression.
 */
@Composable
fun SimpleLineChart(
    points: List<ChartPoint>,
    lineColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    val gridColor = MaterialTheme.colorScheme.surfaceVariant
    val surfaceColor = MaterialTheme.colorScheme.surface
    val maxVal = max(1f, points.maxOfOrNull { it.value } ?: 1f)
    val minVal = points.minOfOrNull { it.value }?.let { if (it > 0f) it * 0.8f else 0f } ?: 0f
    val span = max(1f, maxVal - minVal)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(145.dp)
        ) {
            val topPad = 14.dp.toPx()
            val bottomPad = 10.dp.toPx()
            val h = size.height - topPad - bottomPad

            // 3 subtle horizontal gridlines
            for (i in 0..2) {
                val y = topPad + h * (i / 2f)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            if (points.isEmpty()) return@Canvas
            val coords = points.mapIndexed { idx, pt ->
                val x = if (points.size == 1) size.width / 2f
                else 14.dp.toPx() + (size.width - 28.dp.toPx()) * (idx.toFloat() / (points.size - 1))
                val y = topPad + h * (1f - ((pt.value - minVal) / span).coerceIn(0f, 1f))
                Offset(x, y)
            }

            if (coords.size > 1) {
                val path = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 1 until coords.size) lineTo(coords[i].x, coords[i].y)
                }
                drawPath(
                    path = path,
                    color = lineColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            coords.forEach { pt ->
                drawCircle(color = lineColor, radius = 5.dp.toPx(), center = pt)
                drawCircle(color = surfaceColor, radius = 2.5.dp.toPx(), center = pt)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val visiblePoints = if (points.size <= 7) points else listOf(points.first(), points[points.size / 2], points.last())
            visiblePoints.forEach { pt ->
                Text(
                    text = pt.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Compact macro ring chart + legend for Protein, Carbs, and Fat.
 */
@Composable
fun MacroDonutChart(
    proteinG: Double,
    carbsG: Double,
    fatG: Double,
    modifier: Modifier = Modifier
) {
    val total = (proteinG + carbsG + fatG).toFloat()
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(96.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(88.dp)) {
                val strokeWidth = 12.dp.toPx()
                if (total <= 0f) {
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                } else {
                    val pAngle = (proteinG.toFloat() / total) * 360f
                    val cAngle = (carbsG.toFloat() / total) * 360f
                    val fAngle = (fatG.toFloat() / total) * 360f
                    var start = -90f
                    if (pAngle > 0f) {
                        drawArc(ProteinColor, start, pAngle, false, style = Stroke(strokeWidth))
                        start += pAngle
                    }
                    if (cAngle > 0f) {
                        drawArc(CarbsColor, start, cAngle, false, style = Stroke(strokeWidth))
                        start += cAngle
                    }
                    if (fAngle > 0f) {
                        drawArc(FatColor, start, fAngle, false, style = Stroke(strokeWidth))
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (total > 0f) "${total.toInt()}g" else "—",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "macros",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.width(18.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MacroLegendRow("Protein", proteinG, ProteinColor)
            MacroLegendRow("Carbs", carbsG, CarbsColor)
            MacroLegendRow("Fat", fatG, FatColor)
        }
    }
}

@Composable
private fun MacroLegendRow(label: String, grams: Double, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = "${"%.1f".format(grams)} g",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
