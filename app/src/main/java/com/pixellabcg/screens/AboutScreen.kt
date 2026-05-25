package com.pixellabcg.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pixellabcg.components.GlassCard
import com.pixellabcg.components.PixelLabScaffold
import com.pixellabcg.ui.theme.ThemeMode

@Composable
fun AboutScreen(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onNavigateBack: () -> Unit
) {
    PixelLabScaffold(
        title = "Sobre o Projeto",
        canNavigateBack = true,
        onNavigateBack = onNavigateBack,
        themeMode = themeMode,
        onThemeModeChange = onThemeModeChange
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Trabalho acadêmico",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Aplicativo educacional desenvolvido para demonstrar conceitos fundamentais de Computação Gráfica e Processamento Digital de Imagens. O projeto reúne filtros, histogramas, transformações geométricas e rasterização de linhas em um ambiente interativo para estudo, demonstração e avaliação acadêmica.",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.76f)
                    )
                }
            }

            InfoCard(
                title = "Objetivo acadêmico",
                body = "Projeto desenvolvido como trabalho avaliativo da disciplina de Computação Gráfica, com foco em demonstrações visuais e interativas de algoritmos e técnicas estudadas em sala."
            )
            InfoCard(
                title = "Autores",
                body = "A. Ronaldo Filho e Alberto Gilson."
            )
            InfoCard(
                title = "Instituição",
                body = "Universidade Federal Rural da Amazônia (UFRA), curso de Sistemas de Informação, pelo programa FormaPará."
            )
            InfoCard(
                title = "Disciplina",
                body = "Computação Gráfica."
            )
            InfoCard(
                title = "Professor",
                body = "Koiti Yasojima - koiti.yasojima@ufra.edu.br"
            )
            InfoCard(
                title = "Tecnologias usadas",
                body = "Kotlin, Jetpack Compose, Material 3, Navigation Compose, Canvas API, Activity Result API e processamento nativo de Bitmap."
            )
            InfoCard(
                title = "Funcionalidades",
                body = "Seleção de imagem, filtro passa-alto, filtro passa-baixo, histograma acumulado, transformações geométricas, teoria visual e simulador de Bresenham."
            )
            InfoCard(
                title = "GitHub dos autores",
                body = "A. Ronaldo Filho: https://github.com/antonio-ronaldo-dev\nAlberto Gilson: https://github.com/AlbertoDev-br"
            )
            InfoCard(title = "Versão", body = "1.0.0")
        }
    }
}

@Composable
private fun InfoCard(title: String, body: String) {
    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(body, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.74f))
        }
    }
}
