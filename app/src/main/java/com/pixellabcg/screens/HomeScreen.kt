package com.pixellabcg.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.Compare
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.ImageSearch
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Polyline
import androidx.compose.material.icons.outlined.Transform
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pixellabcg.components.GlassCard
import com.pixellabcg.components.PixelLabScaffold
import com.pixellabcg.navigation.Routes
import com.pixellabcg.ui.theme.CyanGlow
import com.pixellabcg.ui.theme.ElectricBlue
import com.pixellabcg.ui.theme.ThemeMode
import com.pixellabcg.ui.theme.VioletGlow

private data class HomeModule(
    val route: Routes,
    val icon: ImageVector,
    val title: String,
    val description: String,
    val tag: String,
    val accent: Color
)

private val modules = listOf(
    HomeModule(
        Routes.HighPass,
        Icons.Outlined.ImageSearch,
        "Filtro Passa-Alto",
        "Realce bordas, compare imagens e acompanhe o histograma acumulado.",
        "Imagem",
        CyanGlow
    ),
    HomeModule(
        Routes.FilterComparison,
        Icons.Outlined.Compare,
        "Passa-Alto vs Passa-Baixo",
        "Compare nitidez, suavização e aplicações de filtros espaciais.",
        "Filtros",
        ElectricBlue
    ),
    HomeModule(
        Routes.Transformations,
        Icons.Outlined.Transform,
        "Transformações Geométricas",
        "Rotacione, escale e translade figuras com matriz 3x3.",
        "Canvas",
        VioletGlow
    ),
    HomeModule(
        Routes.BresenhamTheory,
        Icons.Outlined.Polyline,
        "Algoritmo de Bresenham",
        "Entenda a decisão pixel a pixel por variável de erro.",
        "Teoria",
        CyanGlow
    ),
    HomeModule(
        Routes.BresenhamSimulator,
        Icons.Outlined.GridOn,
        "Simulador Bresenham",
        "Anime linhas em qualquer direção dentro de uma grade de pixels.",
        "Simulação",
        ElectricBlue
    ),
    HomeModule(
        Routes.Theory,
        Icons.AutoMirrored.Outlined.MenuBook,
        "Explicação Teórica",
        "Revise conceitos de PDI, CG, rasterização e histogramas.",
        "Estudo",
        VioletGlow
    ),
    HomeModule(
        Routes.About,
        Icons.Outlined.Info,
        "Sobre o Projeto",
        "Veja objetivo acadêmico, tecnologias, funcionalidades e versão.",
        "Projeto",
        CyanGlow
    )
)

@Composable
fun HomeScreen(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onNavigate: (String) -> Unit
) {
    PixelLabScaffold(
        title = "Início",
        canNavigateBack = false,
        onNavigateBack = {},
        themeMode = themeMode,
        onThemeModeChange = onThemeModeChange
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 260.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                HomeHero()
            }

            itemsIndexed(modules) { index, module ->
                AnimatedHomeItem(index = index + 1) {
                    HomeModuleCard(module = module, onClick = { onNavigate(module.route.route) })
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeHero() {
    AnimatedHomeItem(index = 0) {
        GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(22.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Brush.linearGradient(listOf(CyanGlow, ElectricBlue, VioletGlow))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoGraph,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Laboratório visual",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Computação Gráfica e Processamento de Imagens",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.74f)
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HeroPill("Offline")
                    HeroPill("Canvas")
                    HeroPill("Bitmap")
                    HeroPill("Compose")
                }
            }
        }
    }
}

@Composable
private fun AnimatedHomeItem(
    index: Int,
    content: @Composable () -> Unit
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 420,
                delayMillis = (index * 55).coerceAtMost(360),
                easing = FastOutSlowInEasing
            )
        )
    }

    Box(
        modifier = Modifier.graphicsLayer {
            alpha = progress.value
            translationY = (1f - progress.value) * 34f
            scaleX = 0.985f + progress.value * 0.015f
            scaleY = 0.985f + progress.value * 0.015f
        }
    ) {
        content()
    }
}

@Composable
private fun HeroPill(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(28.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.24f),
                shape = RoundedCornerShape(28.dp)
            )
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
        )
    }
}

@Composable
private fun HomeModuleCard(
    module: HomeModule,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 174.dp),
        onClick = onClick
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(module.accent.copy(alpha = 0.92f), MaterialTheme.colorScheme.secondary)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = module.icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = module.tag,
                    modifier = Modifier
                        .clip(RoundedCornerShape(28.dp))
                        .background(module.accent.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.76f)
                )
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.54f),
                    modifier = Modifier.size(20.dp)
                )
            }

            Column {
                Text(
                    text = module.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = module.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
