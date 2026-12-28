package com.example.recipes.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.InvertColors
import androidx.compose.material.icons.outlined.InvertColorsOff
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.recipes.ui.theme.CraftPalette
import com.example.recipes.ui.theme.LocalPaletteState
import com.example.recipes.ui.theme.accentColor

// Temporary controls for comparing the palettes. Remove this file once a palette is chosen

private val ButtonShape = RoundedCornerShape(14.dp)

@Composable
fun PalettePicker(modifier: Modifier = Modifier) {
    val state = LocalPaletteState.current
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(CraftPalette.entries) { palette ->
            CategoryChip(
                category = palette.title,
                isSelected = palette == state.palette,
                onClick = { state.palette = palette }
            )
        }
    }
}

/** Every tap makes the current palette a little more saturated, and after the last level resets it. */
@Composable
fun SaturationButton(modifier: Modifier = Modifier) {
    val state = LocalPaletteState.current
    Icon(
        imageVector = if (state.isMostSaturated) Icons.Outlined.InvertColorsOff else Icons.Outlined.InvertColors,
        contentDescription = if (state.isMostSaturated) "Вернуть обычный цвет" else "Сделать цвет насыщеннее",
        tint = accentColor,
        modifier = modifier
            .clip(ButtonShape)
            .border(1.5.dp, accentColor, ButtonShape)
            .clickable(role = Role.Button, onClick = state::saturateMore)
            .padding(horizontal = 9.dp, vertical = 6.dp)
            .size(20.dp)
    )
}
