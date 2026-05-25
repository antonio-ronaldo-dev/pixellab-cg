package com.pixellabcg.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pixellabcg.components.AppButton
import com.pixellabcg.components.GlassCard
import com.pixellabcg.components.PixelGrid
import com.pixellabcg.components.PixelLabScaffold
import com.pixellabcg.model.BresenhamStep
import com.pixellabcg.processing.BresenhamAlgorithm
import com.pixellabcg.ui.theme.ThemeMode
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BresenhamSimulatorScreen(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onNavigateBack: () -> Unit
) {
    val columns = 24
    val rows = 16
    var x0Text by remember { mutableStateOf("2") }
    var y0Text by remember { mutableStateOf("3") }
    var x1Text by remember { mutableStateOf("20") }
    var y1Text by remember { mutableStateOf("12") }
    var startPoint by remember { mutableStateOf(2 to 3) }
    var endPoint by remember { mutableStateOf(20 to 12) }
    var steps by remember { mutableStateOf(BresenhamAlgorithm.bresenhamLine(2, 3, 20, 12)) }
    var visibleCount by remember { mutableIntStateOf(steps.size) }
    var isAnimating by remember { mutableStateOf(false) }
    var speed by remember { mutableFloatStateOf(5f) }

    fun parsePoint(value: String, max: Int): Int {
        return value.toIntOrNull()?.coerceIn(0, max) ?: 0
    }

    fun rebuildLine(): List<BresenhamStep> {
        val x0 = parsePoint(x0Text, columns - 1)
        val y0 = parsePoint(y0Text, rows - 1)
        val x1 = parsePoint(x1Text, columns - 1)
        val y1 = parsePoint(y1Text, rows - 1)
        startPoint = x0 to y0
        endPoint = x1 to y1
        return BresenhamAlgorithm.bresenhamLine(x0, y0, x1, y1)
    }

    fun updateLine(showAll: Boolean) {
        val newSteps = rebuildLine()
        steps = newSteps
        visibleCount = if (showAll) newSteps.size else 0
        isAnimating = false
    }

    fun applyPreset(x0: Int, y0: Int, x1: Int, y1: Int) {
        x0Text = x0.toString()
        y0Text = y0.toString()
        x1Text = x1.toString()
        y1Text = y1.toString()
        startPoint = x0 to y0
        endPoint = x1 to y1
        steps = BresenhamAlgorithm.bresenhamLine(x0, y0, x1, y1)
        visibleCount = steps.size
        isAnimating = false
    }

    LaunchedEffect(isAnimating, speed, steps) {
        if (!isAnimating) return@LaunchedEffect
        if (visibleCount >= steps.size) visibleCount = 0
        while (isAnimating && visibleCount < steps.size) {
            val delayMillis = (850 - speed * 75).toLong().coerceAtLeast(90)
            delay(delayMillis)
            visibleCount = (visibleCount + 1).coerceAtMost(steps.size)
        }
        if (visibleCount >= steps.size) isAnimating = false
    }

    PixelLabScaffold(
        title = "Simulador Bresenham",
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
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PointField("X inicial", x0Text, { x0Text = it }, Modifier.weight(1f))
                        PointField("Y inicial", y0Text, { y0Text = it }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PointField("X final", x1Text, { x1Text = it }, Modifier.weight(1f))
                        PointField("Y final", y1Text, { y1Text = it }, Modifier.weight(1f))
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PresetChip("Horizontal") { applyPreset(2, 7, 21, 7) }
                        PresetChip("Vertical") { applyPreset(12, 2, 12, 14) }
                        PresetChip("Diagonal") { applyPreset(3, 3, 14, 14) }
                        PresetChip("Inclinada suave") { applyPreset(1, 5, 22, 10) }
                        PresetChip("Inclinada forte") { applyPreset(18, 1, 5, 14) }
                    }
                }
            }

            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppButton("Desenhar", onClick = { updateLine(showAll = true) }, icon = Icons.AutoMirrored.Outlined.ArrowForward)
                        AppButton(
                            "Animar",
                            onClick = {
                                updateLine(showAll = false)
                                isAnimating = true
                            },
                            icon = Icons.Outlined.PlayArrow
                        )
                        AppButton("Pausar", onClick = { isAnimating = false }, icon = Icons.Outlined.Pause)
                        AppButton(
                            "Próximo passo",
                            onClick = {
                                isAnimating = false
                                val previousVisible = if (visibleCount >= steps.size) 0 else visibleCount
                                val newSteps = rebuildLine()
                                steps = newSteps
                                visibleCount = (previousVisible + 1).coerceAtMost(newSteps.size)
                            },
                            icon = Icons.Outlined.Animation
                        )
                        AppButton(
                            "Resetar",
                            onClick = {
                                isAnimating = false
                                visibleCount = 0
                            },
                            icon = Icons.Outlined.RestartAlt
                        )
                    }
                    Text("Velocidade: ${speed.toInt()}", color = MaterialTheme.colorScheme.onSurface)
                    Slider(value = speed, onValueChange = { speed = it }, valueRange = 1f..10f)
                }
            }

            GlassCard {
                PixelGrid(
                    columns = columns,
                    rows = rows,
                    steps = steps,
                    visibleCount = visibleCount,
                    start = startPoint,
                    end = endPoint
                )
            }

            GlassCard {
                StepDetails(step = steps.take(visibleCount).lastOrNull(), total = steps.size)
            }
        }
    }
}

@Composable
private fun PointField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input -> onValueChange(input.filter { it.isDigit() }) },
        modifier = modifier,
        singleLine = true,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
    )
}

@Composable
private fun PresetChip(text: String, onClick: () -> Unit) {
    AssistChip(onClick = onClick, label = { Text(text) })
}

@Composable
private fun StepDetails(step: BresenhamStep?, total: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Estado do algoritmo", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        if (step == null) {
            Text("Nenhum pixel pintado ainda. Use Animar ou Próximo passo.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f))
            return
        }
        Text("Pixel atual: (${step.x}, ${step.y})", color = MaterialTheme.colorScheme.onSurface)
        Text("Erro atual: ${step.erro}", color = MaterialTheme.colorScheme.onSurface)
        Text("dx: ${step.dx}   dy: ${step.dy}", color = MaterialTheme.colorScheme.onSurface)
        Text("Decisão: ${step.decisao}", color = MaterialTheme.colorScheme.onSurface)
        Text("Passo: ${step.stepIndex + 1} de $total", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f))
    }
}
