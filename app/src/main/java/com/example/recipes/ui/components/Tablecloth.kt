package com.example.recipes.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.unit.dp
import com.example.recipes.ui.theme.TableclothStripe

private val StripeWidth = 24.dp
private val BlurRadius = 8.dp

/** Draws a faint checkered tablecloth behind the content. Its edges are soft on Android 12 and newer. */
fun Modifier.tablecloth(): Modifier = drawWithCache {
    val blurRadius = BlurRadius.toPx()
    // Recorded once, so that scrolling doesn't draw and blur the stripes again
    val layer = obtainGraphicsLayer()
    layer.renderEffect = BlurEffect(blurRadius, blurRadius)
    layer.record { drawStripes() }
    onDrawBehind { drawLayer(layer) }
}

private fun DrawScope.drawStripes() {
    val stripe = StripeWidth.toPx()
    var x = 0f
    while (x < size.width) {
        drawRect(TableclothStripe, topLeft = Offset(x, 0f), size = Size(stripe, size.height))
        x += stripe * 2
    }
    var y = 0f
    while (y < size.height) {
        drawRect(TableclothStripe, topLeft = Offset(0f, y), size = Size(size.width, stripe))
        y += stripe * 2
    }
}
