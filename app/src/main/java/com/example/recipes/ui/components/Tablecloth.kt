package com.example.recipes.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.unit.dp
import com.example.recipes.ui.theme.CraftPalette
import com.example.recipes.ui.theme.LocalPaletteState
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

private val StripeWidth = 24.dp
private val BlurRadius = 8.dp

/**
 * Page with the tablecloth behind the content.
 *
 * @param content Gets the state for glass that shows the tablecloth through.
 */
@Composable
fun TableclothPage(modifier: Modifier = Modifier, content: @Composable (clothState: HazeState) -> Unit) {
    val clothState = remember { HazeState() }
    Box(modifier) {
        // Separate from the content, because glass can't be inside of what it shows through
        Box(
            modifier = Modifier
                .matchParentSize()
                .hazeSource(clothState)
                .tablecloth(LocalPaletteState.current.value)
        )
        content(clothState)
    }
}

/** Draws a faint checkered tablecloth behind the content. Its edges are soft on Android 12 and newer. */
fun Modifier.tablecloth(palette: CraftPalette): Modifier = drawWithCache {
    val blurRadius = BlurRadius.toPx()
    // Recorded once, so that scrolling doesn't draw and blur the stripes again
    val layer = obtainGraphicsLayer()
    layer.renderEffect = BlurEffect(blurRadius, blurRadius)
    layer.record { drawStripes(palette) }
    onDrawBehind { drawLayer(layer) }
}

private fun DrawScope.drawStripes(palette: CraftPalette) {
    val stripe = StripeWidth.toPx()
    var x = 0f
    while (x < size.width) {
        drawRect(palette.vertical, topLeft = Offset(x, 0f), size = Size(stripe, size.height))
        x += stripe * 2
    }
    var y = 0f
    while (y < size.height) {
        drawRect(palette.horizontal, topLeft = Offset(0f, y), size = Size(size.width, stripe))
        y += stripe * 2
    }
}
