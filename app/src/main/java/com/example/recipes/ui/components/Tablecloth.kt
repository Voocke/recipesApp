package com.example.recipes.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val StripeWidth = 24.dp

/** Colors of the checkered tablecloth. The checks are darker where the stripes cross. */
enum class TableclothPalette(val title: String, val vertical: Color, val horizontal: Color) {
    TERRACOTTA("Терракота", Color(0x0AB85032)),
    CHERRY("Вишня", Color(0x0A9D333D)),
    SAGE("Шалфей", Color(0x0C4C735E)),
    CORNFLOWER("Василёк", Color(0x0C437085)),
    MUSTARD("Горчица", Color(0x12C98A1B)),
    LINEN("Лён", Color(0x0A6B5B52)),
    GARDEN("Сад", vertical = Color(0x0AB85032), horizontal = Color(0x0E4C735E)),
    SUMMER("Лето", vertical = Color(0x12C98A1B), horizontal = Color(0x0C437085));

    constructor(title: String, color: Color) : this(title, color, color)
}

/** Draws a faint checkered tablecloth behind the content. */
fun Modifier.tablecloth(palette: TableclothPalette): Modifier = drawBehind {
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

/** Temporary buttons for comparing the palettes. Remove them once a palette is chosen. */
@Composable
fun TableclothPicker(
    selected: TableclothPalette,
    onSelect: (TableclothPalette) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(TableclothPalette.entries) { palette ->
            CategoryChip(
                category = palette.title,
                isSelected = palette == selected,
                onClick = { onSelect(palette) },
                categoryColor = palette.vertical.copy(alpha = 1f)
            )
        }
    }
}
