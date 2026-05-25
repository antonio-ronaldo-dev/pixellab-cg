package com.pixellabcg.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max

@Composable
fun HistogramChart(
    cumulativeHistogram: IntArray?,
    modifier: Modifier = Modifier
) {
    if (cumulativeHistogram == null || cumulativeHistogram.isEmpty()) {
        Text(
            text = "O histograma acumulado aparecerá depois que uma imagem for processada.",
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
        )
        return
    }

    val progress = remember { Animatable(0f) }
    LaunchedEffect(cumulativeHistogram.contentHashCode()) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 900))
    }
    val textMeasurer = rememberTextMeasurer()
    val axisColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.56f)
    val lineColor = MaterialTheme.colorScheme.primary
    val fillColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
    val maxValue = max(1, cumulativeHistogram.maxOrNull() ?: 1)

    BoxWithConstraints(modifier = modifier.fillMaxWidth().height(220.dp)) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val left = 42f
            val right = size.width - 16f
            val top = 16f
            val bottom = size.height - 34f
            val width = right - left
            val height = bottom - top

            drawLine(axisColor, Offset(left, top), Offset(left, bottom), strokeWidth = 2f)
            drawLine(axisColor, Offset(left, bottom), Offset(right, bottom), strokeWidth = 2f)

            val visibleCount = (cumulativeHistogram.size * progress.value).toInt().coerceIn(1, cumulativeHistogram.size)
            val path = Path()
            val fillPath = Path()

            for (i in 0 until visibleCount) {
                val x = left + width * (i / 255f)
                val normalized = cumulativeHistogram[i].toFloat() / maxValue
                val y = bottom - height * normalized
                if (i == 0) {
                    path.moveTo(x, y)
                    fillPath.moveTo(x, bottom)
                    fillPath.lineTo(x, y)
                } else {
                    path.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
            }

            val lastX = left + width * ((visibleCount - 1) / 255f)
            fillPath.lineTo(lastX, bottom)
            fillPath.close()

            drawPath(fillPath, fillColor)
            drawPath(path, lineColor, style = Stroke(width = 4f))

            val labelStyle = TextStyle(color = axisColor, fontSize = 11.sp)
            drawText(textMeasurer, "0", Offset(left - 4f, bottom + 8f), style = labelStyle)
            drawText(textMeasurer, "255", Offset(right - 24f, bottom + 8f), style = labelStyle)
            drawText(textMeasurer, "Total: ${cumulativeHistogram.last()}", Offset(left, top - 8f), style = labelStyle)
        }
    }
}
