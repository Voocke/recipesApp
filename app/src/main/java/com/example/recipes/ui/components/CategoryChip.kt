package com.example.recipes.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.recipes.ui.theme.HandwrittenFamily
import com.example.recipes.ui.theme.InkDark
import com.example.recipes.ui.theme.getCategoryColor

private val ChipShape = RoundedCornerShape(16.dp)
private val ChipRingShape = RoundedCornerShape(20.dp)

/**
 * Category filter chip filled with the color of the category. A dark ring marks the selected one.
 *
 * @param category Category name (e.g. "Dinner", "Soup", "Breakfast", "Dessert", "Lunch").
 * @param isSelected Whether this category is currently selected.
 * @param onClick Callback triggered on click.
 * @param modifier Modifier for positioning and styling.
 * @param categoryColor Color associated with this category.
 */
@Composable
fun CategoryChip(
    category: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    categoryColor: Color = getCategoryColor(category)
) {
    // The ring always takes up space, so selecting a chip doesn't move its neighbors
    val ringColor by animateColorAsState(
        targetValue = if (isSelected) InkDark else Color.Transparent,
        label = "chipRingColor"
    )

    Text(
        text = category,
        fontFamily = HandwrittenFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 20.sp,
        color = Color.White,
        modifier = modifier
            .border(2.dp, ringColor, ChipRingShape)
            .padding(4.dp)
            .clip(ChipShape)
            .background(categoryColor)
            .selectable(
                selected = isSelected,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 7.dp)
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFF9F6EE)
@Composable
private fun CategoryChipPreview() {
    Row(modifier = Modifier.padding(16.dp)) {
        CategoryChip(
            category = "Ужин",
            isSelected = true,
            onClick = {},
            modifier = Modifier.padding(end = 8.dp)
        )
        CategoryChip(
            category = "Супы",
            isSelected = false,
            onClick = {},
            modifier = Modifier.padding(end = 8.dp)
        )
        CategoryChip(
            category = "Десерты",
            isSelected = false,
            onClick = {}
        )
    }
}
