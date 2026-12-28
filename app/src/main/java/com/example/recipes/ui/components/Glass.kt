package com.example.recipes.ui.components

import android.os.Build
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.recipes.ui.theme.DottedBorderColor
import com.example.recipes.ui.theme.PaperCream
import com.example.recipes.ui.theme.accentColor
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource

/**
 * Color of the glass and how dense it is.
 *
 * @param frostedAlpha Density of the frosted glass, enough for its text over any photo.
 * @param liquidAlpha Lowest density of the liquid glass, which gets denser by itself where needed.
 * @param liquidBlur Blur of the content behind the liquid glass.
 */
enum class GlassTint(
    val color: Color,
    val frostedAlpha: Float,
    val liquidAlpha: Float,
    val liquidBlur: Dp = 6.dp
) {
    /** For dark text and icons. */
    PAPER(PaperCream, frostedAlpha = 0.6f, liquidAlpha = 0.35f),

    /** For a list of options over recipes. A large glass looks thicker, so it blurs more. */
    MENU(PaperCream, frostedAlpha = 0.7f, liquidAlpha = 0.5f, liquidBlur = 14.dp),

    /** For a list of options over recipes. */
    MENU(PaperCream, 0.7f),

    /** For a white icon of the main action. */
    ACCENT(accentColor, frostedAlpha = 0.7f, liquidAlpha = 0.6f)
}

/** Connects glass with the content behind it. */
@Stable
class GlassState internal constructor(internal val contentLayer: GraphicsLayer) {
    internal val hazeState = HazeState()
    internal var contentCoordinates: LayoutCoordinates? = null
}

@Composable
fun rememberGlassState(): GlassState {
    val contentLayer = rememberGraphicsLayer()
    return remember(contentLayer) { GlassState(contentLayer) }
}

/** Marks the content that is visible through the glass with the same [state]. */
fun Modifier.glassSource(state: GlassState): Modifier =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        this
            .onPlaced { state.contentCoordinates = it }
            .drawWithContent {
                state.contentLayer.record { this@drawWithContent.drawContent() }
                drawLayer(state.contentLayer)
            }
    } else {
        hazeSource(state.hazeState)
    }

/**
 * Glass background: liquid glass that bends the content behind it on Android 13 and newer,
 * frosted glass on Android 12, and a translucent color on older versions.
 *
 * @param state State passed to [glassSource] on the content behind the glass.
 * The glass itself must not be inside that content.
 */
@Composable
fun Modifier.glass(
    state: GlassState,
    shape: Shape,
    tint: GlassTint = GlassTint.PAPER
): Modifier =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        liquidGlass(state, shape, tint)
    } else {
        this
            .clip(shape)
            .hazeEffect(state = state.hazeState, style = frostedStyle(tint.color, tint.frostedAlpha))
            .border(1.5.dp, FrostedEdge, shape)
    }

private fun frostedStyle(color: Color, alpha: Float) = HazeStyle(
    backgroundColor = PaperCream,
    tint = HazeTint(color.copy(alpha = alpha)),
    blurRadius = 20.dp,
    noiseFactor = 0.05f,
    // Without blur the text needs a denser background
    fallbackTint = HazeTint(color.copy(alpha = 0.92f))
)

/** Light edge at the top that fades down, like light on the rim of glass. */
private val FrostedEdge = Brush.verticalGradient(listOf(Color.White, DottedBorderColor))
