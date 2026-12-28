package com.example.recipes.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BakeryDining
import androidx.compose.material.icons.outlined.Blender
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.Cookie
import androidx.compose.material.icons.outlined.Egg
import androidx.compose.material.icons.outlined.RamenDining
import androidx.compose.material.icons.outlined.SoupKitchen
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.recipes.R
import com.example.recipes.ui.theme.DottedBorderColor
import com.example.recipes.ui.theme.SageGreen
import com.example.recipes.ui.theme.Terracotta

/** Faint picture on the page, made of [tile]s repeated in both directions. */
enum class PaperPattern(val title: String, val tile: Dp, val color: Color) {
    KITCHEN("Посуда", tile = 168.dp, color = Terracotta.copy(alpha = 0.13f)),
    HERBS("Травы", tile = 144.dp, color = SageGreen.copy(alpha = 0.28f)),
    GRID("Клетка", tile = 96.dp, color = DottedBorderColor.copy(alpha = 0.45f)),
    GINGHAM("Скатерть", tile = 48.dp, color = Terracotta.copy(alpha = 0.08f)),
    NONE("Без фона", tile = 0.dp, color = Color.Transparent)
}

/** One drawing inside a tile. [x] and [y] are its center. */
private class Stamp(
    val painter: Painter,
    val x: Dp,
    val y: Dp,
    val size: Dp,
    val rotation: Float = 0f
)

@Composable
fun Modifier.paperPattern(pattern: PaperPattern): Modifier {
    val stamps = stampsOf(pattern)
    if (stamps.isEmpty()) return this

    return drawBehind {
        val tile = pattern.tile.toPx()
        val colorFilter = ColorFilter.tint(pattern.color)
        for (row in 0..(size.height / tile).toInt()) {
            for (column in 0..(size.width / tile).toInt()) {
                stamps.forEach { stamp ->
                    drawStamp(stamp, Offset(column * tile, row * tile), colorFilter)
                }
            }
        }
    }
}

private fun DrawScope.drawStamp(stamp: Stamp, tileOffset: Offset, colorFilter: ColorFilter) {
    val side = stamp.size.toPx()
    withTransform({
        translate(
            left = tileOffset.x + stamp.x.toPx() - side / 2,
            top = tileOffset.y + stamp.y.toPx() - side / 2
        )
        rotate(stamp.rotation, pivot = Offset(side / 2, side / 2))
    }) {
        with(stamp.painter) {
            draw(size = Size(side, side), colorFilter = colorFilter)
        }
    }
}

@Composable
private fun stampsOf(pattern: PaperPattern): List<Stamp> = when (pattern) {
    PaperPattern.NONE -> emptyList()
    PaperPattern.GRID -> listOf(
        Stamp(painterResource(R.drawable.pattern_grid), x = 48.dp, y = 48.dp, size = 96.dp)
    )
    PaperPattern.GINGHAM -> listOf(
        Stamp(painterResource(R.drawable.pattern_gingham), x = 24.dp, y = 24.dp, size = 48.dp)
    )
    PaperPattern.HERBS -> {
        val sprig = painterResource(R.drawable.pattern_sprig)
        val berries = painterResource(R.drawable.pattern_berries)
        listOf(
            Stamp(sprig, x = 36.dp, y = 38.dp, size = 52.dp, rotation = -20f),
            Stamp(berries, x = 108.dp, y = 34.dp, size = 42.dp, rotation = 18f),
            Stamp(berries, x = 34.dp, y = 110.dp, size = 42.dp, rotation = -40f),
            Stamp(sprig, x = 106.dp, y = 106.dp, size = 52.dp, rotation = 35f)
        )
    }
    PaperPattern.KITCHEN -> listOf(
        Stamp(rememberVectorPainter(Icons.Outlined.SoupKitchen), 28.dp, 28.dp, 30.dp, -14f),
        Stamp(rememberVectorPainter(Icons.Outlined.Egg), 84.dp, 28.dp, 26.dp, 12f),
        Stamp(rememberVectorPainter(Icons.Outlined.Coffee), 140.dp, 28.dp, 30.dp, -8f),
        Stamp(rememberVectorPainter(Icons.Outlined.BakeryDining), 56.dp, 84.dp, 30.dp, 16f),
        Stamp(rememberVectorPainter(Icons.Outlined.Blender), 112.dp, 84.dp, 30.dp, -12f),
        Stamp(rememberVectorPainter(Icons.Outlined.Cake), 28.dp, 140.dp, 28.dp, 8f),
        Stamp(rememberVectorPainter(Icons.Outlined.RamenDining), 84.dp, 140.dp, 30.dp, -10f),
        Stamp(rememberVectorPainter(Icons.Outlined.Cookie), 140.dp, 140.dp, 28.dp, 20f)
    )
}

/** Temporary buttons for comparing the patterns. Remove them once a pattern is chosen. */
@Composable
fun PaperPatternPicker(
    selected: PaperPattern,
    onSelect: (PaperPattern) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(PaperPattern.entries) { pattern ->
            CategoryChip(
                category = pattern.title,
                isSelected = pattern == selected,
                onClick = { onSelect(pattern) }
            )
        }
    }
}
