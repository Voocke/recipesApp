package com.example.recipes.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private const val SATURATION_LEVELS = 4

/**
 * Colors that change together across the app.
 *
 * @param accent Buttons, tags, and highlights. White text on it has a contrast of at least 4.5:1.
 * @param vertical Vertical stripes of the tablecloth behind the content.
 * @param horizontal Horizontal stripes. The checks are darker where the stripes cross.
 */
enum class CraftPalette(
    val title: String,
    val accent: Color,
    val vertical: Color,
    val horizontal: Color = vertical
) {
    TERRACOTTA("Терракота", accent = Terracotta, vertical = Color(0x0AB85032)),
    CHERRY("Вишня", accent = Color(0xFF9D333D), vertical = Color(0x0A9D333D)),
    SAGE("Шалфей", accent = Color(0xFF4C735E), vertical = Color(0x0C4C735E)),
    CORNFLOWER("Василёк", accent = Color(0xFF437085), vertical = Color(0x0C437085)),
    MUSTARD("Горчица", accent = Color(0xFF8D6813), vertical = Color(0x12C98A1B)),
    LINEN("Лён", accent = Color(0xFF6B5B52), vertical = Color(0x0A6B5B52)),
    GARDEN(
        "Сад",
        accent = Color(0xFF4C735E),
        vertical = Color(0x0AB85032),
        horizontal = Color(0x0E4C735E)
    ),
    SUMMER(
        "Лето",
        accent = Color(0xFF437085),
        vertical = Color(0x12C98A1B),
        horizontal = Color(0x0C437085)
    )
}

/** The chosen palette and how much its colors are intensified. */
@Stable
class PaletteState(palette: CraftPalette = CraftPalette.TERRACOTTA, saturation: Int = 0) {
    var palette by mutableStateOf(palette)
    var saturation by mutableIntStateOf(saturation)
        private set

    val isMostSaturated: Boolean get() = saturation == SATURATION_LEVELS - 1

    val accent: Color get() = palette.accent.saturated(saturation)
    val verticalStripe: Color get() = stripe(palette.vertical)
    val horizontalStripe: Color get() = stripe(palette.horizontal)

    /** Makes the colors a little more saturated. After the last level they become normal again. */
    fun saturateMore() {
        saturation = (saturation + 1) % SATURATION_LEVELS
    }

    private fun stripe(color: Color): Color =
        color.saturated(saturation).copy(alpha = color.alpha * (1 + 0.5f * saturation))

    companion object {
        val Saver = listSaver<PaletteState, Int>(
            save = { listOf(it.palette.ordinal, it.saturation) },
            restore = { PaletteState(CraftPalette.entries[it[0]], it[1]) }
        )
    }
}

/** Slightly darkens the color too, so that white text on it stays as readable. */
private fun Color.saturated(level: Int): Color {
    val gray = 0.2126f * red + 0.7152f * green + 0.0722f * blue
    val saturation = 1 + 0.2f * level
    val brightness = 1 - 0.04f * level
    fun channel(value: Float) = ((gray + (value - gray) * saturation) * brightness).coerceIn(0f, 1f)
    return Color(channel(red), channel(green), channel(blue), alpha)
}

val LocalPaletteState = staticCompositionLocalOf { PaletteState() }

/** Accent color of the chosen palette. */
val accentColor: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalPaletteState.current.accent

@Composable
fun rememberPaletteState(): PaletteState = rememberSaveable(saver = PaletteState.Saver) { PaletteState() }
