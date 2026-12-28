package com.example.recipes.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.InvertColors
import androidx.compose.material.icons.outlined.InvertColorsOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.recipes.ui.theme.CraftPalette
import com.example.recipes.ui.theme.InkDark
import com.example.recipes.ui.theme.LocalPaletteState
import com.example.recipes.ui.theme.ScriptLabel
import com.example.recipes.ui.theme.accentColor

// Temporary controls for comparing the palettes. Remove this file once a palette is chosen

private val ButtonShape = RoundedCornerShape(14.dp)

/** Buttons painted in the shades they turn on. */
@Composable
fun PalettePicker(modifier: Modifier = Modifier) {
    val state = LocalPaletteState.current
    LazyRow(
        modifier = modifier.selectableGroup(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(CraftPalette.entries) { palette ->
            val isSelected = palette == state.palette
            Text(
                text = palette.title,
                style = ScriptLabel,
                color = Color.White,
                modifier = Modifier
                    .clip(ButtonShape)
                    .background(state.accentOf(palette))
                    .border(2.5.dp, if (isSelected) InkDark else Color.Transparent, ButtonShape)
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { state.palette = palette }
                    )
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }
    }
}

/** Shows the saturation level. Every tap raises it, and after the last level resets it. */
@Composable
fun SaturationButton(modifier: Modifier = Modifier) {
    val state = LocalPaletteState.current
    Row(
        modifier = modifier
            .clip(ButtonShape)
            .border(1.5.dp, accentColor, ButtonShape)
            .clickable(role = Role.Button, onClick = state::saturateMore)
            .padding(horizontal = 6.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (state.isMostSaturated) Icons.Outlined.InvertColorsOff else Icons.Outlined.InvertColors,
            contentDescription = if (state.isMostSaturated) "Вернуть обычный цвет" else "Сделать цвет насыщеннее",
            tint = accentColor,
            modifier = Modifier.size(20.dp)
        )
        Text(text = state.saturation.toString(), style = ScriptLabel, color = accentColor)
    }
}
