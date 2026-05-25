package com.pixellabcg.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pixellabcg.screens.AboutScreen
import com.pixellabcg.screens.BresenhamSimulatorScreen
import com.pixellabcg.screens.BresenhamTheoryScreen
import com.pixellabcg.screens.FilterComparisonScreen
import com.pixellabcg.screens.HighPassFilterScreen
import com.pixellabcg.screens.HomeScreen
import com.pixellabcg.screens.TheoryScreen
import com.pixellabcg.screens.TransformationsScreen
import com.pixellabcg.ui.theme.ThemeMode

@Composable
fun AppNavigation(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit
) {
    val navController = rememberNavController()
    val navigateBack = { navController.popBackStack(); Unit }

    NavHost(
        navController = navController,
        startDestination = Routes.Home.route,
        enterTransition = {
            fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                slideInHorizontally(tween(360, easing = FastOutSlowInEasing)) { it / 5 } +
                scaleIn(tween(360, easing = FastOutSlowInEasing), initialScale = 0.985f)
        },
        exitTransition = {
            fadeOut(tween(160, easing = FastOutSlowInEasing)) +
                slideOutHorizontally(tween(260, easing = FastOutSlowInEasing)) { -it / 10 } +
                scaleOut(tween(260, easing = FastOutSlowInEasing), targetScale = 0.99f)
        },
        popEnterTransition = {
            fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                slideInHorizontally(tween(360, easing = FastOutSlowInEasing)) { -it / 5 } +
                scaleIn(tween(360, easing = FastOutSlowInEasing), initialScale = 0.985f)
        },
        popExitTransition = {
            fadeOut(tween(160, easing = FastOutSlowInEasing)) +
                slideOutHorizontally(tween(260, easing = FastOutSlowInEasing)) { it / 10 } +
                scaleOut(tween(260, easing = FastOutSlowInEasing), targetScale = 0.99f)
        }
    ) {
        composable(Routes.Home.route) {
            HomeScreen(
                themeMode = themeMode,
                onThemeModeChange = onThemeModeChange,
                onNavigate = { route -> navController.navigate(route) }
            )
        }
        composable(Routes.HighPass.route) {
            HighPassFilterScreen(themeMode, onThemeModeChange, navigateBack)
        }
        composable(Routes.FilterComparison.route) {
            FilterComparisonScreen(themeMode, onThemeModeChange, navigateBack)
        }
        composable(Routes.Transformations.route) {
            TransformationsScreen(themeMode, onThemeModeChange, navigateBack)
        }
        composable(Routes.BresenhamTheory.route) {
            BresenhamTheoryScreen(themeMode, onThemeModeChange, navigateBack)
        }
        composable(Routes.BresenhamSimulator.route) {
            BresenhamSimulatorScreen(themeMode, onThemeModeChange, navigateBack)
        }
        composable(Routes.Theory.route) {
            TheoryScreen(themeMode, onThemeModeChange, navigateBack)
        }
        composable(Routes.About.route) {
            AboutScreen(themeMode, onThemeModeChange, navigateBack)
        }
    }
}
