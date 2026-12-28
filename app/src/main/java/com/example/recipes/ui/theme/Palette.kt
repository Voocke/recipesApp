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
private const val INITIAL_SATURATION = 2
private const val STRIPE_ALPHA = 0.047f

/**
 * Shades of cornflower blue to choose from.
 *
 * @param accent Buttons, tags, and highlights. White text on it has a contrast of at least 4.5:1.
 */
enum class CraftPalette(val title: String, val accent: Color) {
    CORNFLOWER("Василёк", Color(0xFF437085)),
    SKY("Небо", Color(0xFF3F7B99)),
    SEA("Волна", Color(0xFF34747D)),
    DENIM("Деним", Color(0xFF466C93)),
    IRIS("Ирис", Color(0xFF566394)),
    STORM("Гроза", Color(0xFF465E6F)),
    DEEP("Глубина", Color(0xFF2F5A76)),
    NIGHT("Ночь", Color(0xFF2F496A))
}

/** The chosen palette and how much its colors are intensified. */
@Stable
class PaletteState(palette: CraftPalette = CraftPalette.CORNFLOWER, saturation: Int = INITIAL_SATURATION) {
    var palette by mutableStateOf(palette)
    var saturation by mutableIntStateOf(saturation)
        private set

    val isMostSaturated: Boolean get() = saturation == SATURATION_LEVELS - 1

    val accent: Color get() = accentOf(palette)

    /** Stripes of the tablecloth behind the content. The checks are darker where the stripes cross. */
    val stripe: Color get() = accent.copy(alpha = STRIPE_ALPHA * (1 + 0.5f * saturation))

    /** Accent color that [palette] would have at the current saturation. */
    fun accentOf(palette: CraftPalette): Color = palette.accent.saturated(saturation)

    /** Makes the colors a little more saturated. After the last level they become normal again. */
    fun saturateMore() {
        saturation = (saturation + 1) % SATURATION_LEVELS
    }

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
