package com.pixellabcg

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.pixellabcg.navigation.AppNavigation
import com.pixellabcg.ui.theme.PixelLabTheme
import com.pixellabcg.ui.theme.ThemeMode

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val preferences = getSharedPreferences("pixel_lab_cg_preferences", MODE_PRIVATE)
        val savedTheme = preferences.getString("theme_mode", ThemeMode.System.name)
        val initialTheme = runCatching { ThemeMode.valueOf(savedTheme ?: ThemeMode.System.name) }
            .getOrDefault(ThemeMode.System)

        setContent {
            var themeMode by remember { mutableStateOf(initialTheme) }

            PixelLabTheme(themeMode = themeMode) {
                AppNavigation(
                    themeMode = themeMode,
                    onThemeModeChange = { mode ->
                        themeMode = mode
                        preferences.edit().putString("theme_mode", mode.name).apply()
                    }
                )
            }
        }
    }
}
