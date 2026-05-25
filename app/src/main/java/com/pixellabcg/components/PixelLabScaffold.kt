package com.pixellabcg.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.pixellabcg.ui.theme.ThemeMode

@Composable
fun PixelLabScaffold(
    title: String,
    canNavigateBack: Boolean,
    onNavigateBack: () -> Unit,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    ScreenBackground {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
                AppTopBar(
                    title = title,
                    canNavigateBack = canNavigateBack,
                    onNavigateBack = onNavigateBack,
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange
                )
            }
        ) { padding ->
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                content(padding)
            }
        }
    }
}
