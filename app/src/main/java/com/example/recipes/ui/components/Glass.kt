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
import com.example.recipes.ui.theme.accentColor
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

/**
 * Color of the glass.
 *
 * @param alpha Density of the color, enough for what is written on the glass.
 */
enum class GlassTint(val color: Color, val alpha: Float) {
    /** For dark text and icons over any photo. */
    PAPER(PaperCream, 0.6f),

    /** For a list of options over recipes. Dense, so that bright photos don't color it. */
    MENU(PaperCream, 0.88f),

    /** For a white icon of the main action. */
    ACCENT(accentColor, 0.7f)
}

private fun glassStyle(tint: Color) = HazeStyle(
    backgroundColor = PaperCream,
    tint = HazeTint(tint),
    blurRadius = 20.dp,
    noiseFactor = 0.05f,
    // Android 12 and older can't blur, so the text needs a denser background there
    fallbackTint = HazeTint(tint.copy(alpha = 0.92f))
)

/** Light edge at the top that fades down, like light on the rim of glass. */
private val GlassEdge = Brush.verticalGradient(listOf(Color.White, DottedBorderColor))

/**
 * Frosted glass background.
 *
 * @param hazeState State passed to `Modifier.hazeSource` on the content behind the glass.
 * The glass itself must not be inside that content.
 */
fun Modifier.glass(hazeState: HazeState, shape: Shape, tint: GlassTint = GlassTint.PAPER): Modifier = this
    .clip(shape)
    .hazeEffect(state = hazeState, style = glassStyle(tint.color.copy(alpha = tint.alpha)))
    .border(1.5.dp, GlassEdge, shape)
