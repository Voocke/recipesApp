package com.example.recipes.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.recipes.ui.theme.PaperCream

/** Length of the fade below the status bar. */
private val ScrimFade = 16.dp

/**
 * Covers the content that scrolls under the status bar, so that it doesn't mix with the clock.
 *
 * @param isVisible Whether there is something under the status bar to cover.
 */
@Composable
fun Modifier.statusBarScrim(isVisible: Boolean): Modifier {
    val opacity by animateFloatAsState(targetValue = if (isVisible) 1f else 0f, label = "statusBarScrim")
    val statusBarHeight = WindowInsets.statusBars.getTop(LocalDensity.current)
    return drawWithContent {
        drawContent()
        if (opacity > 0f && statusBarHeight > 0) {
            val height = statusBarHeight + ScrimFade.toPx()
            drawRect(
                brush = Brush.verticalGradient(
                    0f to PaperCream,
                    statusBarHeight / height to PaperCream.copy(alpha = 0.94f),
                    1f to PaperCream.copy(alpha = 0f),
                    startY = 0f,
                    endY = height
                ),
                size = Size(size.width, height),
                alpha = opacity
            )
        }
    }
}
