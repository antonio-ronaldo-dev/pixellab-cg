package com.pixellabcg.navigation

sealed class Routes(val route: String, val title: String) {
    data object Home : Routes("home", "PixelLab CG")
    data object HighPass : Routes("high_pass", "Filtro Passa-Alto")
    data object FilterComparison : Routes("filter_comparison", "Passa-Alto vs Passa-Baixo")
    data object Transformations : Routes("transformations", "Transformações Geométricas")
    data object BresenhamTheory : Routes("bresenham_theory", "Algoritmo de Bresenham")
    data object BresenhamSimulator : Routes("bresenham_simulator", "Simulador Bresenham")
    data object Theory : Routes("theory", "Explicação Teórica")
    data object About : Routes("about", "Sobre o Projeto")
}
