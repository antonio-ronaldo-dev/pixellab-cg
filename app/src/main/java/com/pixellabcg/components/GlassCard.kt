package com.pixellabcg.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.pixellabcg.ui.theme.GlassStrokeDark
import com.pixellabcg.ui.theme.GlassStrokeLight

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    showAccent: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val targetElevation = if (pressed) 2.dp else if (dark) 10.dp else 5.dp
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "cardScale"
    )
    val elevation by animateDpAsState(
        targetValue = targetElevation,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "cardElevation"
    )
    val shape = RoundedCornerShape(8.dp)
    val tint = if (dark) Color.White.copy(alpha = 0.11f) else Color.White.copy(alpha = 0.94f)
    val stroke = if (dark) GlassStrokeDark else GlassStrokeLight
    val cardBrush = if (dark) {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.14f),
                tint,
                MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.98f),
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
            )
        )
    }
    val accentBrush = Brush.horizontalGradient(
        listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary,
            MaterialTheme.colorScheme.tertiary
        )
    )
    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(elevation = elevation, shape = shape, clip = false)
            .clip(shape)
            .background(cardBrush)
            .drawBehind {
                if (showAccent) {
                    drawRect(
                        brush = accentBrush,
                        size = Size(size.width, 3.dp.toPx())
                    )
                }
            }
            .border(BorderStroke(1.dp, stroke), shape)
            .then(clickableModifier)
            .padding(contentPadding),
        content = content
    )
}
