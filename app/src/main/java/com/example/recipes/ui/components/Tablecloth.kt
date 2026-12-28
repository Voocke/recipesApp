package com.example.recipes.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import com.example.recipes.ui.theme.PaletteState

private val StripeWidth = 24.dp

/** Draws a faint checkered tablecloth in the color of the palette behind the content. */
fun Modifier.tablecloth(palette: PaletteState): Modifier = drawBehind {
    val color = palette.stripe
    val width = StripeWidth.toPx()
    var x = 0f
    while (x < size.width) {
        drawRect(color, topLeft = Offset(x, 0f), size = Size(width, size.height))
        x += width * 2
    }
    var y = 0f
    while (y < size.height) {
        drawRect(color, topLeft = Offset(0f, y), size = Size(size.width, width))
        y += width * 2
    }
}
