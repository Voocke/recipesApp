package com.example.recipes.ui.components

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/** Makes the clock and other status bar icons white, or dark as everywhere else in the app. */
@Composable
fun StatusBarIcons(areWhite: Boolean) {
    val view = LocalView.current
    DisposableEffect(view, areWhite) {
        val controller = (view.context as? Activity)?.window?.let { window ->
            WindowCompat.getInsetsController(window, view)
        }
        controller?.isAppearanceLightStatusBars = !areWhite
        onDispose { controller?.isAppearanceLightStatusBars = true }
    }
}
