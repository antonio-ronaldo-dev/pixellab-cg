package com.pixellabcg.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pixellabcg.components.PixelLabScaffold
import com.pixellabcg.components.TheoryCard
import com.pixellabcg.ui.theme.ThemeMode

@Composable
fun TheoryScreen(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onNavigateBack: () -> Unit
) {
    val sections = listOf(
        "Processamento Digital de Imagens" to "É a área que estuda como representar, transformar e analisar imagens digitais. Cada imagem é uma matriz de pixels, e cada pixel armazena valores de cor ou intensidade.",
        "Filtros Espaciais" to "São operações aplicadas diretamente sobre os pixels e seus vizinhos. Uma pequena matriz, chamada máscara ou kernel, percorre a imagem para produzir realce, suavização ou detecção de padrões.",
        "Filtro Passa-Alto" to "Destaca mudanças rápidas de intensidade. Por isso, evidencia bordas, contornos, textura e detalhes finos, sendo muito usado em nitidez e análise de formas.",
        "Filtro Passa-Baixo" to "Reduz variações bruscas e suaviza a imagem. Ele pode diminuir ruídos, criar desfoque e preparar a imagem para etapas posteriores de análise.",
        "Histograma" to "Mostra quantos pixels existem em cada nível de intensidade. Em imagens em escala de cinza, o eixo horizontal vai de 0 a 255.",
        "Histograma Acumulado" to "Soma progressivamente as frequências do histograma. Ele mostra quantos pixels possuem intensidade menor ou igual a cada valor analisado.",
        "Transformações Geométricas" to "Alteram a posição, o tamanho ou a orientação de objetos. Translação move, escala redimensiona e rotação gira em torno de um ponto.",
        "Rasterização" to "É o processo de converter formas matemáticas, como linhas e polígonos, em pixels desenhados na tela.",
        "Algoritmo de Bresenham" to "É um algoritmo eficiente para rasterizar linhas escolhendo, passo a passo, o pixel mais próximo da reta ideal por meio de uma variável de erro."
    )

    PixelLabScaffold(
        title = "Explicação Teórica",
        canNavigateBack = true,
        onNavigateBack = onNavigateBack,
        themeMode = themeMode,
        onThemeModeChange = onThemeModeChange
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            sections.forEachIndexed { index, (title, body) ->
                TheoryCard(
                    title = title,
                    body = body,
                    initiallyExpanded = index == 0
                )
            }
        }
    }
}
