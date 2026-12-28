package com.example.recipes.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BlurOff
import androidx.compose.material.icons.outlined.BlurOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.recipes.ui.theme.ScriptLabel
import com.example.recipes.ui.theme.accentColor

// Temporary controls for comparing the backgrounds. Remove this file once a background is chosen

private val ButtonShape = RoundedCornerShape(14.dp)

@Composable
fun BackgroundPicker(
    selected: PageBackground,
    onSelect: (PageBackground) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(PageBackground.entries) { background ->
            CategoryChip(
                category = background.title,
                isSelected = background == selected,
                onClick = { onSelect(background) }
            )
        }
    }
}

/** Shows the number of the current blur. Every tap makes the blur stronger, and after the last one turns it off. */
@Composable
fun BlurButton(blur: BackgroundBlur, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(ButtonShape)
            .border(1.5.dp, accentColor, ButtonShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (blur == BackgroundBlur.NONE) Icons.Outlined.BlurOff else Icons.Outlined.BlurOn,
            contentDescription = "Размытие фона",
            tint = accentColor,
            modifier = Modifier.size(20.dp)
        )
        Text(text = blur.ordinal.toString(), style = ScriptLabel, color = accentColor)
    }
}
