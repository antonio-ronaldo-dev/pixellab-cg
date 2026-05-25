package com.pixellabcg.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import com.pixellabcg.model.BresenhamStep
import kotlin.math.floor
import kotlin.math.min

@Composable
fun PixelGrid(
    columns: Int,
    rows: Int,
    steps: List<BresenhamStep>,
    visibleCount: Int,
    start: Pair<Int, Int>,
    end: Pair<Int, Int>,
    modifier: Modifier = Modifier
) {
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f)
    val background = MaterialTheme.colorScheme.surface.copy(alpha = 0.34f)
    val paintedColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.88f)
    val currentColor = MaterialTheme.colorScheme.secondary
    val startColor = Color(0xFF22C55E)
    val endColor = Color(0xFFF97316)
    val pulse by rememberInfiniteTransition(label = "pixelPulse").animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 680),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pixelPulseValue"
    )

    Canvas(modifier = modifier.fillMaxWidth().aspectRatio(columns.toFloat() / rows.toFloat())) {
        val cell = min(size.width / columns, size.height / rows)
        val gridWidth = cell * columns
        val gridHeight = cell * rows
        val originX = (size.width - gridWidth) / 2f
        val originY = (size.height - gridHeight) / 2f

        drawRect(background, topLeft = Offset(originX, originY), size = Size(gridWidth, gridHeight))

        steps.take(visibleCount).forEachIndexed { index, step ->
            val isCurrent = index == visibleCount - 1
            val color = if (isCurrent) currentColor else paintedColor
            drawRect(
                color = color,
                topLeft = Offset(originX + step.x * cell, originY + step.y * cell),
                size = Size(cell, cell)
            )
            if (isCurrent) {
                val inset = cell * (0.10f + (1f - pulse) * 0.08f)
                drawRect(
                    color = currentColor.copy(alpha = 0.32f * pulse),
                    topLeft = Offset(originX + step.x * cell - inset, originY + step.y * cell - inset),
                    size = Size(cell + inset * 2f, cell + inset * 2f),
                    style = Stroke(width = 4f * pulse)
                )
            }
        }

        drawPointCell(start.first, start.second, columns, rows, originX, originY, cell, startColor)
        drawPointCell(end.first, end.second, columns, rows, originX, originY, cell, endColor)

        for (x in 0..columns) {
            val px = originX + x * cell
            drawLine(gridColor, Offset(px, originY), Offset(px, originY + gridHeight), strokeWidth = 1f)
        }
        for (y in 0..rows) {
            val py = originY + y * cell
            drawLine(gridColor, Offset(originX, py), Offset(originX + gridWidth, py), strokeWidth = 1f)
        }

        drawRect(
            color = gridColor.copy(alpha = 0.42f),
            topLeft = Offset(originX, originY),
            size = Size(gridWidth, gridHeight),
            style = Stroke(width = 2f)
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPointCell(
    x: Int,
    y: Int,
    columns: Int,
    rows: Int,
    originX: Float,
    originY: Float,
    cell: Float,
    color: Color
) {
    if (x !in 0 until columns || y !in 0 until rows) return
    drawRect(
        color = color,
        topLeft = Offset(originX + x * cell + cell * 0.16f, originY + y * cell + cell * 0.16f),
        size = Size(floor(cell * 0.68f), floor(cell * 0.68f))
    )
}
