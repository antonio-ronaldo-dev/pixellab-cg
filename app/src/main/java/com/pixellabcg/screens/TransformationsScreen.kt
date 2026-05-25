package com.pixellabcg.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import com.pixellabcg.components.AppButton
import com.pixellabcg.components.GlassCard
import com.pixellabcg.components.PixelLabScaffold
import com.pixellabcg.model.ShapeType
import com.pixellabcg.processing.GeometryUtils
import com.pixellabcg.ui.theme.ThemeMode
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TransformationsScreen(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onNavigateBack: () -> Unit
) {
    var shapeType by remember { mutableStateOf(ShapeType.Square) }
    var rotation by remember { mutableFloatStateOf(45f) }
    var scale by remember { mutableFloatStateOf(1.2f) }
    var translationX by remember { mutableFloatStateOf(30f) }
    var translationY by remember { mutableFloatStateOf(-20f) }

    PixelLabScaffold(
        title = "Transformações Geométricas",
        canNavigateBack = true,
        onNavigateBack = onNavigateBack,
        themeMode = themeMode,
        onThemeModeChange = onThemeModeChange
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Translação altera a posição. Escala altera o tamanho. Rotação altera a orientação.",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ShapeType.entries.forEach { shape ->
                            FilterChip(
                                selected = shapeType == shape,
                                onClick = { shapeType = shape },
                                label = { Text(shape.label) }
                            )
                        }
                    }
                }
            }

            GlassCard {
                TransformationCanvas(
                    shapeType = shapeType,
                    rotation = rotation,
                    scale = scale,
                    translationX = translationX,
                    translationY = translationY
                )
            }

            GlassCard {
                TransformationMatrix(
                    rotation = rotation,
                    scale = scale,
                    translationX = translationX,
                    translationY = translationY
                )
            }

            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    TransformationSlider(
                        label = "Rotação: ${rotation.toInt()}°",
                        value = rotation,
                        range = 0f..360f,
                        onChange = { rotation = it }
                    )
                    TransformationSlider(
                        label = "Escala: ${"%.2f".format(scale)}x",
                        value = scale,
                        range = 0.5f..3f,
                        onChange = { scale = it }
                    )
                    TransformationSlider(
                        label = "Translação X: ${translationX.toInt()}",
                        value = translationX,
                        range = -140f..140f,
                        onChange = { translationX = it }
                    )
                    TransformationSlider(
                        label = "Translação Y: ${translationY.toInt()}",
                        value = translationY,
                        range = -140f..140f,
                        onChange = { translationY = it }
                    )
                    AppButton(
                        text = "Resetar",
                        icon = Icons.Outlined.RestartAlt,
                        onClick = {
                            rotation = 0f
                            scale = 1f
                            translationX = 0f
                            translationY = 0f
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TransformationMatrix(
    rotation: Float,
    scale: Float,
    translationX: Float,
    translationY: Float
) {
    val radians = Math.toRadians(rotation.toDouble())
    val cosValue = cos(radians) * scale
    val sinValue = sin(radians) * scale

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Matriz homogênea 3x3",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = """
                |[ ${formatMatrixValue(cosValue)}  ${formatMatrixValue(-sinValue)}  ${formatMatrixValue(translationX.toDouble())} ]
                |[ ${formatMatrixValue(sinValue)}  ${formatMatrixValue(cosValue)}  ${formatMatrixValue(translationY.toDouble())} ]
                |[ 0.00  0.00  1.00 ]
            """.trimMargin(),
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

private fun formatMatrixValue(value: Double): String = "%6.2f".format(value)

@Composable
private fun TransformationSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column {
        Text(label, color = MaterialTheme.colorScheme.onSurface)
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}

@Composable
private fun TransformationCanvas(
    shapeType: ShapeType,
    rotation: Float,
    scale: Float,
    translationX: Float,
    translationY: Float
) {
    val animatedRotation by animateFloatAsState(rotation, label = "rotation")
    val animatedScale by animateFloatAsState(scale, label = "scale")
    val animatedX by animateFloatAsState(translationX, label = "translationX")
    val animatedY by animateFloatAsState(translationY, label = "translationY")
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    val axisColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
    val ghostColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)
    val figureColor = MaterialTheme.colorScheme.primary

    Canvas(modifier = Modifier.fillMaxWidth().height(360.dp)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val gridStep = 32f

        var x = center.x % gridStep
        while (x < size.width) {
            drawLine(gridColor, Offset(x, 0f), Offset(x, size.height))
            x += gridStep
        }
        var y = center.y % gridStep
        while (y < size.height) {
            drawLine(gridColor, Offset(0f, y), Offset(size.width, y))
            y += gridStep
        }

        drawLine(axisColor, Offset(0f, center.y), Offset(size.width, center.y), strokeWidth = 2f)
        drawLine(axisColor, Offset(center.x, 0f), Offset(center.x, size.height), strokeWidth = 2f)

        withTransform({ translate(center.x, center.y) }) {
            drawShape(shapeType, 96f, ghostColor, Stroke(width = 3f))
        }

        withTransform({
            translate(center.x + animatedX, center.y + animatedY)
            rotate(animatedRotation, pivot = Offset.Zero)
            scale(animatedScale, animatedScale, pivot = Offset.Zero)
        }) {
            drawShape(shapeType, 96f, figureColor, Stroke(width = 7f))
        }
    }
}

private fun DrawScope.drawShape(
    shapeType: ShapeType,
    size: Float,
    color: Color,
    style: DrawStyle
) {
    if (shapeType == ShapeType.Circle) {
        drawCircle(color = color, radius = size / 2f, style = style)
        return
    }

    val path = Path()
    GeometryUtils.polygonFor(shapeType, size).forEachIndexed { index, point ->
        if (index == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
    }
    path.close()
    drawPath(path = path, color = color, style = style)
}
