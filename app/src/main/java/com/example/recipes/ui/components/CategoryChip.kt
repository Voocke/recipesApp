package com.example.recipes.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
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
import com.example.recipes.ui.theme.HandwrittenFamily
import com.example.recipes.ui.theme.InkDark
import dev.chrisbanes.haze.HazeState

private val CategoryChipShape = RoundedCornerShape(16.dp)
private val ChipPadding = 14.dp
private val ChipTextStyle = TextStyle(
    fontFamily = HandwrittenFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 18.sp,
    lineHeight = 20.sp
)

/**
 * Category filter chip styled for the craft notebook theme. It is made of glass.
 *
 * @param category Category name (e.g. "Dinner", "Soup", "Breakfast", "Dessert", "Lunch").
 * @param isSelected Whether this category is currently selected.
 * @param onClick Callback triggered on click.
 * @param hazeState State passed to `Modifier.hazeSource` on the content behind the chip.
 * @param modifier Modifier for positioning and styling.
 * @param width Width of the chip, usually from [rememberChipWidth]. A longer name ends with "…".
 */
@Composable
fun CategoryChip(
    category: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    hazeState: HazeState,
    modifier: Modifier = Modifier,
    width: Dp = Dp.Unspecified
) {
    val animatedTextColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else InkDark,
        label = "chipTextColor"
    )

    Box(
        modifier = modifier
            .width(width)
            .glass(hazeState, CategoryChipShape, tint = if (isSelected) GlassTint.SELECTED else GlassTint.CLEAR)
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
    TableclothPage { clothState ->
        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CategoryChip(category = "Ужин", isSelected = true, onClick = {}, hazeState = clothState)
            CategoryChip(category = "Супы", isSelected = false, onClick = {}, hazeState = clothState)
            CategoryChip(category = "Десерты", isSelected = false, onClick = {}, hazeState = clothState)
        }
    }
}
