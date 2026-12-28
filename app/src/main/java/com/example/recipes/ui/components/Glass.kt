package com.example.recipes.ui.components

import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.example.recipes.ui.theme.DottedBorderColor
import com.example.recipes.ui.theme.PaperCream
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

private val GlassStyle = HazeStyle(
    backgroundColor = PaperCream,
    // Dense enough for dark text over a dark photo
    tint = HazeTint(PaperCream.copy(alpha = 0.6f)),
    blurRadius = 20.dp,
    noiseFactor = 0.05f,
    // Android 12 and older can't blur, so the text needs a denser background there
    fallbackTint = HazeTint(PaperCream.copy(alpha = 0.92f))
)

/** Light edge at the top that fades down, like light on the rim of glass. */
private val GlassEdge = Brush.verticalGradient(listOf(Color.White, DottedBorderColor))

/**
 * Frosted glass background.
 *
 * @param hazeState State passed to `Modifier.hazeSource` on the content behind the glass.
 * The glass itself must not be inside that content.
 */
fun Modifier.glass(hazeState: HazeState, shape: Shape): Modifier = this
    .clip(shape)
    .hazeEffect(state = hazeState, style = GlassStyle)
    .border(1.5.dp, GlassEdge, shape)
