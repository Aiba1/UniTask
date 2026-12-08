package com.example.unitask.ui

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.unitask.domain.model.ThemeMode
import com.example.unitask.presentation.viewmodel.ThemeViewModel
import com.example.unitask.ui.navigation.AppNavigation
import com.example.unitask.ui.theme.UniTaskTheme
import org.koin.androidx.compose.koinViewModel

/** Applies the saved theme to the whole app. */
@Composable
fun UniTaskApp(
    viewModel: ThemeViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // Wait for the setting instead of flashing the wrong theme for a few frames.
    val themeMode = uiState.themeMode ?: return
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    SystemBarIconsEffect(darkTheme)
    UniTaskTheme(darkTheme = darkTheme) {
        AppNavigation()
    }
}

/** enableEdgeToEdge() follows the system theme, which may differ from the one chosen in the app. */
@Composable
private fun SystemBarIconsEffect(darkTheme: Boolean) {
    val window = LocalActivity.current?.window ?: return
    SideEffect {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !darkTheme
            isAppearanceLightNavigationBars = !darkTheme
        }
    }
}
