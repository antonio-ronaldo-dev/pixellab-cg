package com.pixellabcg.screens

import android.Manifest
import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pixellabcg.components.AppButton
import com.pixellabcg.components.BeforeAfterImageView
import com.pixellabcg.components.BeforeAfterSliderView
import com.pixellabcg.components.GlassCard
import com.pixellabcg.components.HistogramChart
import com.pixellabcg.components.PixelLabScaffold
import com.pixellabcg.components.SectionTitle
import com.pixellabcg.processing.BitmapUtils
import com.pixellabcg.processing.HistogramUtils
import com.pixellabcg.processing.ImageFilters
import com.pixellabcg.ui.theme.ThemeMode
import com.pixellabcg.utils.ImageExporter
import com.pixellabcg.utils.PermissionsUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HighPassFilterScreen(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sampleBitmap = remember { ImageFilters.createSampleBitmap() }
    var originalBitmap by remember { mutableStateOf<Bitmap?>(sampleBitmap) }
    var grayscaleBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var filteredBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var cumulativeHistogram by remember { mutableStateOf<IntArray?>(null) }
    var intensity by remember { mutableFloatStateOf(1f) }
    var isProcessing by remember { mutableStateOf(false) }

    fun exportProcessed(bitmap: Bitmap) {
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                ImageExporter.exportBitmap(context, bitmap)
            }
            Toast.makeText(
                context,
                result.fold(
                    onSuccess = { "Imagem exportada para a galeria." },
                    onFailure = { "Erro ao exportar: ${it.message}" }
                ),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val bitmap = filteredBitmap
        if (granted && bitmap != null) {
            exportProcessed(bitmap)
        } else {
            Toast.makeText(context, "Permissão negada para salvar a imagem.", Toast.LENGTH_SHORT).show()
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isProcessing = true
                originalBitmap = withContext(Dispatchers.IO) {
                    BitmapUtils.loadBitmapFromUri(context, uri)
                }
                isProcessing = false
            }
        }
    }

    LaunchedEffect(originalBitmap, intensity) {
        val source = originalBitmap ?: return@LaunchedEffect
        isProcessing = true
        val result = withContext(Dispatchers.Default) {
            val grayscale = ImageFilters.toGrayscale(source)
            val filtered = ImageFilters.applyHighPassFilter(source, intensity)
            val histogram = HistogramUtils.calculateHistogram(filtered)
            Triple(grayscale, filtered, HistogramUtils.calculateCumulativeHistogram(histogram))
        }
        grayscaleBitmap = result.first
        filteredBitmap = result.second
        cumulativeHistogram = result.third
        isProcessing = false
    }

    PixelLabScaffold(
        title = "Filtro Passa-Alto",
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
                    Text(
                        text = "Realce de bordas com matriz passa-alto",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "A imagem é convertida para escala de cinza e processada com a máscara [-1 -1 -1; -1 8 -1; -1 -1 -1]. A intensidade mistura o resultado da convolução ao valor original do pixel.",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.74f)
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AppButton(
                            text = "Selecionar imagem",
                            onClick = { imagePicker.launch("image/*") },
                            icon = Icons.Outlined.PhotoLibrary
                        )
                        AppButton(
                            text = "Usar amostra",
                            onClick = { originalBitmap = sampleBitmap },
                            icon = Icons.Outlined.Refresh
                        )
                        AppButton(
                            text = "Exportar imagem processada",
                            enabled = filteredBitmap != null,
                            onClick = {
                                val bitmap = filteredBitmap ?: return@AppButton
                                if (PermissionsUtils.hasLegacyWritePermission(context)) {
                                    exportProcessed(bitmap)
                                } else {
                                    permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                                }
                            },
                            icon = Icons.Outlined.Download
                        )
                    }
                }
            }

            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Intensidade: ${"%.2f".format(intensity)}",
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (isProcessing) {
                            CircularProgressIndicator(strokeWidth = 2.dp)
                        }
                    }
                    Slider(
                        value = intensity,
                        onValueChange = { intensity = it },
                        valueRange = 0f..2f
                    )
                    Text(
                        text = "0 preserva a escala de cinza; 1 aplica o filtro normal; 2 intensifica o realce.",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f)
                    )
                }
            }

            SectionTitle(text = "Comparador antes/depois")
            GlassCard(contentPadding = PaddingValues(14.dp)) {
                BeforeAfterSliderView(
                    before = originalBitmap ?: grayscaleBitmap,
                    after = filteredBitmap
                )
            }

            SectionTitle(text = "Pré-visualizações")
            GlassCard(contentPadding = PaddingValues(14.dp)) {
                BeforeAfterImageView(
                    before = originalBitmap ?: grayscaleBitmap,
                    after = filteredBitmap
                )
            }

            SectionTitle(text = "Histograma acumulado")
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HistogramChart(cumulativeHistogram = cumulativeHistogram)
                    Text(
                        text = cumulativeHistogram?.lastOrNull()?.let { "Total acumulado: $it pixels" }
                            ?: "Selecione uma imagem para calcular o histograma.",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.70f)
                    )
                }
            }
        }
    }
}
