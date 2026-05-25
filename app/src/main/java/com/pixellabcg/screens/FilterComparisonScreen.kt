package com.pixellabcg.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.BlurOn
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pixellabcg.components.AppButton
import com.pixellabcg.components.GlassCard
import com.pixellabcg.components.ImagePreview
import com.pixellabcg.components.PixelLabScaffold
import com.pixellabcg.components.SectionTitle
import com.pixellabcg.processing.BitmapUtils
import com.pixellabcg.processing.ImageFilters
import com.pixellabcg.ui.theme.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun FilterComparisonScreen(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sampleBitmap = remember { ImageFilters.createSampleBitmap() }
    var sourceBitmap by remember { mutableStateOf<Bitmap>(sampleBitmap) }
    var highPass by remember { mutableStateOf<Bitmap?>(null) }
    var lowPass by remember { mutableStateOf<Bitmap?>(null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            scope.launch {
                BitmapUtils.loadBitmapFromUri(context, uri)?.let { sourceBitmap = it }
            }
        }
    }

    LaunchedEffect(sourceBitmap) {
        val processed = withContext(Dispatchers.Default) {
            ImageFilters.applyHighPassFilter(sourceBitmap, 1f) to ImageFilters.applyLowPassFilter(sourceBitmap)
        }
        highPass = processed.first
        lowPass = processed.second
    }

    PixelLabScaffold(
        title = "Passa-Alto vs Passa-Baixo",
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
            FilterExplanationCard(
                icon = Icons.Outlined.AutoFixHigh,
                title = "Filtro Passa-Alto",
                body = "O filtro passa-alto destaca mudanças bruscas de intensidade, realçando bordas, contornos e detalhes finos da imagem.",
                applications = listOf("detecção de bordas", "realce de nitidez", "identificação de contornos", "análise de formas")
            )

            FilterExplanationCard(
                icon = Icons.Outlined.BlurOn,
                title = "Filtro Passa-Baixo",
                body = "O filtro passa-baixo suaviza a imagem, reduzindo ruídos e variações bruscas de intensidade.",
                applications = listOf("redução de ruído", "desfoque", "suavização", "pré-processamento de imagens")
            )

            GlassCard {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppButton(
                        text = "Selecionar imagem",
                        onClick = { imagePicker.launch("image/*") },
                        icon = Icons.Outlined.PhotoLibrary
                    )
                    AppButton(
                        text = "Usar exemplo",
                        onClick = { sourceBitmap = sampleBitmap },
                        icon = Icons.Outlined.Refresh
                    )
                }
            }

            SectionTitle(text = "Demonstração visual")
            GlassCard(contentPadding = PaddingValues(14.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ImagePreview(label = "Imagem original", bitmap = sourceBitmap, modifier = Modifier.fillMaxWidth())
                    ImagePreview(label = "Passa-alto", bitmap = highPass, modifier = Modifier.fillMaxWidth())
                    ImagePreview(label = "Passa-baixo", bitmap = lowPass, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun FilterExplanationCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String,
    applications: List<String>
) {
    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = title,
                    modifier = Modifier.padding(start = 10.dp),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(text = body, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.76f))
            Text(
                text = "Aplicações: ${applications.joinToString(", ")}.",
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.70f)
            )
        }
    }
}
