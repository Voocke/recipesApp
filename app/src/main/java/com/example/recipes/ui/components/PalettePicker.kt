package com.example.recipes.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.recipes.ui.theme.CraftPalette
import com.example.recipes.ui.theme.InkDark
import com.example.recipes.ui.theme.LocalPaletteState
import com.example.recipes.ui.theme.ScriptLabel

private val ButtonShape = RoundedCornerShape(14.dp)

/**
 * Buttons painted in the colors they turn on.
 *
 * Temporary, for comparing the palettes. Remove this file once a palette is chosen.
 */
@Composable
fun PalettePicker(modifier: Modifier = Modifier) {
    var selectedPalette by LocalPaletteState.current
    LazyRow(
        modifier = modifier.selectableGroup(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(CraftPalette.entries) { palette ->
            val isSelected = palette == selectedPalette
            Text(
                text = palette.title,
                style = ScriptLabel,
                color = Color.White,
                modifier = Modifier
                    .clip(ButtonShape)
                    .background(palette.accent)
                    .border(2.5.dp, if (isSelected) InkDark else Color.Transparent, ButtonShape)
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { selectedPalette = palette }
                    )
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }
    }
}
