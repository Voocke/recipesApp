package com.example.recipes.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.recipes.ui.theme.BakedMilk
import com.example.recipes.ui.theme.DottedBorderColor
import com.example.recipes.ui.theme.HandwrittenFamily
import com.example.recipes.ui.theme.InkDark
import com.example.recipes.ui.theme.getCategoryColor

private val CategoryChipShape = RoundedCornerShape(16.dp)
private val ChipPadding = 14.dp
private val ChipTextStyle = TextStyle(
    fontFamily = HandwrittenFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 18.sp,
    lineHeight = 20.sp
)

/**
 * Colored category filter chip styled for the craft notebook theme.
 *
 * @param category Category name (e.g. "Dinner", "Soup", "Breakfast", "Dessert", "Lunch").
 * @param isSelected Whether this category is currently selected.
 * @param onClick Callback triggered on click.
 * @param modifier Modifier for positioning and styling.
 * @param width Width of the chip, usually from [rememberChipWidth]. A longer name ends with "…".
 * @param categoryColor Background of the selected chip.
 */
@Composable
fun CategoryChip(
    category: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = Dp.Unspecified,
    categoryColor: Color = getCategoryColor(category)
) {
    val chipShape = CategoryChipShape

    val animatedBg by animateColorAsState(
        targetValue = if (isSelected) categoryColor else BakedMilk,
        label = "chipBgColor"
    )

    val animatedTextColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else InkDark,
        label = "chipTextColor"
    )

    val borderModifier = if (isSelected) {
        Modifier
    } else {
        Modifier.border(
            width = 1.dp,
            color = DottedBorderColor,
            shape = chipShape
        )
    }

    val shadowElevation = if (isSelected) 2.dp else 0.dp

    Box(
        modifier = modifier
            .width(width)
            .shadow(elevation = shadowElevation, shape = chipShape)
            .clip(chipShape)
            .background(color = animatedBg, shape = chipShape)
            .then(borderModifier)
            .selectable(
                selected = isSelected,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = ChipPadding, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = category,
            style = ChipTextStyle,
            color = animatedTextColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Width that fits the longest of [categories], so that all chips can be the same. */
@Composable
fun rememberChipWidth(categories: List<String>): Dp {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(categories, textMeasurer, density) {
        val textWidth = categories.maxOf { textMeasurer.measure(it, ChipTextStyle).size.width }
        // One more dp, because rounding must not cut off the longest name
        with(density) { textWidth.toDp() } + ChipPadding * 2 + 1.dp
    }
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
