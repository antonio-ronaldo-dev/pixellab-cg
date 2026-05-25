package com.pixellabcg.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.luminance
import com.pixellabcg.ui.theme.CyanGlow
import com.pixellabcg.ui.theme.DeepNavy
import com.pixellabcg.ui.theme.LightBlueBg
import com.pixellabcg.ui.theme.LightSurface
import com.pixellabcg.ui.theme.LightSurfaceAlt
import com.pixellabcg.ui.theme.VioletGlow

@Composable
fun ScreenBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val colors = if (dark) {
        listOf(
            DeepNavy,
            MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            DeepNavy.copy(alpha = 0.98f)
        )
    } else {
        listOf(
            LightSurface,
            LightBlueBg,
            LightSurfaceAlt,
            CyanGlow.copy(alpha = 0.10f)
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors)),
        content = content
    )
}
