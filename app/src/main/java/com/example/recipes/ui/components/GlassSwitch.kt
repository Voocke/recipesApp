package com.example.recipes.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.recipes.ui.theme.InkDark
import com.example.recipes.ui.theme.ScriptLabel
import com.example.recipes.ui.theme.accentColor
import dev.chrisbanes.haze.HazeState

/** Softer than the default 1500, so the thumb visibly slides. */
private const val SLIDE_STIFFNESS = 600f

/** Lets the glass show through, but keeps the white text readable. */
private const val THUMB_ALPHA = 0.8f

/**
 * Glass capsule with a thumb that slides to the selected option.
 *
 * @param hazeState State passed to `Modifier.hazeSource` on the content behind the switch.
 */
@Composable
fun GlassSwitch(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    hazeState: HazeState,
    modifier: Modifier = Modifier
) {
    val thumbPosition by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = spring(stiffness = SLIDE_STIFFNESS),
        label = "thumbPosition"
    )

    val thumbColor = accentColor.copy(alpha = THUMB_ALPHA)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .glass(hazeState, CircleShape)
            .padding(4.dp)
            .drawBehind {
                val thumbWidth = size.width / options.size
                drawRoundRect(
                    color = thumbColor,
                    topLeft = Offset(x = thumbWidth * thumbPosition, y = 0f),
                    size = Size(thumbWidth, size.height),
                    cornerRadius = CornerRadius(size.height / 2)
                )
            }
            .selectableGroup(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEachIndexed { index, option ->
            val isSelected = index == selectedIndex
            val textColor by animateColorAsState(
                targetValue = if (isSelected) Color.White else InkDark,
                animationSpec = spring(stiffness = SLIDE_STIFFNESS),
                label = "optionTextColor"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .selectable(
                        selected = isSelected,
                        role = Role.Tab,
                        onClick = { onSelect(index) }
                    )
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option,
                    style = ScriptLabel,
                    color = textColor,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
