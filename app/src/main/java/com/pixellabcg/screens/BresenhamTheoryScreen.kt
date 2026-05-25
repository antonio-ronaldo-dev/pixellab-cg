package com.pixellabcg.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.pixellabcg.components.GlassCard
import com.pixellabcg.components.PixelLabScaffold
import com.pixellabcg.components.SectionTitle
import com.pixellabcg.processing.BresenhamAlgorithm
import com.pixellabcg.ui.theme.ThemeMode
import kotlin.math.min

@Composable
fun BresenhamTheoryScreen(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onNavigateBack: () -> Unit
) {
    PixelLabScaffold(
        title = "Algoritmo de Bresenham",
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
                Text(
                    text = "O algoritmo de Bresenham é usado para desenhar linhas em uma tela formada por pixels. Como uma linha matemática pode passar entre pixels, o algoritmo escolhe, a cada passo, o pixel mais próximo da reta ideal. Para isso, ele usa uma variável de erro que indica se o próximo pixel deve continuar na mesma linha ou avançar também no eixo Y.",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                )
            }

            SectionTitle(text = "Ilustração visual")
            GlassCard {
                BresenhamIllustration()
            }

            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TheoryLine("O que é", "Um método incremental para rasterizar linhas em grades de pixels.")
                    TheoryLine("Para que serve", "Desenhar linhas em telas, editores, jogos e sistemas gráficos com baixo custo computacional.")
                    TheoryLine("Variável de erro", "Ela mede o afastamento entre a reta ideal e o pixel escolhido, guiando a próxima decisão.")
                    TheoryLine("Eficiência", "Usa apenas somas, subtrações e comparações, evitando cálculos com ponto flutuante.")
                }
            }
        }
    }
}

@Composable
private fun TheoryLine(title: String, body: String) {
    Column {
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        Text(body, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f))
    }
}

@Composable
private fun BresenhamIllustration() {
    val steps = BresenhamAlgorithm.bresenhamLine(1, 7, 10, 2)
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f)
    val lineColor = MaterialTheme.colorScheme.secondary
    val pixelColor = MaterialTheme.colorScheme.primary
    val candidateColor = Color(0xFFF97316)

    Canvas(modifier = Modifier.fillMaxWidth().height(280.dp)) {
        val columns = 12
        val rows = 9
        val cell = min(size.width / columns, size.height / rows)
        val gridWidth = cell * columns
        val gridHeight = cell * rows
        val originX = (size.width - gridWidth) / 2f
        val originY = (size.height - gridHeight) / 2f

        for (x in 0..columns) {
            val px = originX + x * cell
            drawLine(gridColor, Offset(px, originY), Offset(px, originY + gridHeight))
        }
        for (y in 0..rows) {
            val py = originY + y * cell
            drawLine(gridColor, Offset(originX, py), Offset(originX + gridWidth, py))
        }

        val start = Offset(originX + 1.5f * cell, originY + 7.5f * cell)
        val end = Offset(originX + 10.5f * cell, originY + 2.5f * cell)
        drawLine(lineColor.copy(alpha = 0.72f), start, end, strokeWidth = 4f)

        steps.forEach { step ->
            drawRect(
                color = pixelColor.copy(alpha = 0.86f),
                topLeft = Offset(originX + step.x * cell, originY + step.y * cell),
                size = Size(cell, cell)
            )
        }

        listOf(5 to 5, 6 to 4).forEach { (x, y) ->
            drawRect(
                color = candidateColor,
                topLeft = Offset(originX + x * cell + cell * 0.18f, originY + y * cell + cell * 0.18f),
                size = Size(cell * 0.64f, cell * 0.64f),
                style = Stroke(width = 4f)
            )
        }
    }
}
