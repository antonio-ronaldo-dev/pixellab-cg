package com.pixellabcg.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

@Composable
fun BeforeAfterImageView(
    before: Bitmap?,
    after: Bitmap?,
    beforeLabel: String = "Original",
    afterLabel: String = "Processada",
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ImagePreview(
            label = beforeLabel,
            bitmap = before,
            modifier = Modifier.weight(1f)
        )
        ImagePreview(
            label = afterLabel,
            bitmap = after,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun BeforeAfterSliderView(
    before: Bitmap?,
    after: Bitmap?,
    modifier: Modifier = Modifier
) {
    val reference = after ?: before
    if (reference == null) {
        ImagePreview(
            label = "Comparador",
            bitmap = null,
            modifier = modifier
        )
        return
    }

    val beforeImage = remember(before) { before?.asImageBitmap() }
    val afterImage = remember(after) { after?.asImageBitmap() }
    var fraction by remember { mutableFloatStateOf(0.5f) }
    var widthPx by remember { mutableIntStateOf(1) }
    val aspectRatio = reference.width.toFloat() / reference.height.coerceAtLeast(1)
    val handleColor = MaterialTheme.colorScheme.primary
    val scrimColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.36f)

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Comparador interativo",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 180.dp)
                .aspectRatio(aspectRatio)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.74f),
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                        )
                    )
                )
                .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f), RoundedCornerShape(8.dp))
                .onSizeChanged { widthPx = it.width.coerceAtLeast(1) }
                .pointerInput(widthPx) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            fraction = (offset.x / widthPx).coerceIn(0f, 1f)
                        },
                        onDrag = { change, _ ->
                            fraction = (change.position.x / widthPx).coerceIn(0f, 1f)
                            change.consume()
                        }
                    )
                }
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val dstSize = IntSize(size.width.toInt(), size.height.toInt())
                beforeImage?.let {
                    drawImage(
                        image = it,
                        srcOffset = IntOffset.Zero,
                        srcSize = IntSize(it.width, it.height),
                        dstOffset = IntOffset.Zero,
                        dstSize = dstSize
                    )
                }

                afterImage?.let {
                    clipRect(right = size.width * fraction) {
                        drawImage(
                            image = it,
                            srcOffset = IntOffset.Zero,
                            srcSize = IntSize(it.width, it.height),
                            dstOffset = IntOffset.Zero,
                            dstSize = dstSize
                        )
                    }
                }

                val handleX = size.width * fraction
                drawRect(
                    color = scrimColor,
                    topLeft = Offset(0f, 0f),
                    size = Size(handleX, size.height)
                )
                drawLine(
                    color = handleColor,
                    start = Offset(handleX, 0f),
                    end = Offset(handleX, size.height),
                    strokeWidth = 5f
                )
                drawCircle(
                    color = handleColor,
                    radius = 18f,
                    center = Offset(handleX.coerceIn(18f, size.width - 18f), size.height / 2f)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ImageLabel("Processada")
                ImageLabel("Original")
            }
        }
    }
}

@Composable
fun ImagePreview(
    label: String,
    bitmap: Bitmap?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 160.dp)
                .aspectRatio(1.05f)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.70f),
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                        )
                    )
                )
                .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = label,
                    modifier = Modifier.fillMaxSize().padding(8.dp),
                    contentScale = ContentScale.Fit
                )
            } else {
                Text(
                    text = "Sem imagem",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f)
                )
            }
        }
    }
}

@Composable
private fun ImageLabel(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(28.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.78f))
            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f), RoundedCornerShape(28.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f)
        )
    }
}
