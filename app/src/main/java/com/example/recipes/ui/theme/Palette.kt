package com.example.recipes.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private const val STRIPE_ALPHA = 0.094f

// Light colors need denser stripes to be visible on the paper
private val HoneyStripe = Color(0x29C98A1B)
private val OrangeStripe = Color(0x1FE07B2E)
private val GreenStripe = Color(0x1A4C735E)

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
    val vertical: Color = accent.copy(alpha = STRIPE_ALPHA),
    val horizontal: Color = vertical
) {
    IRIS("Ирис", accent = Color(0xFF4A5B9A)),
    TERRACOTTA("Терракота", accent = Color(0xFFB04A2C)),
    PUMPKIN("Тыква", accent = Color(0xFFAD5010), vertical = OrangeStripe),
    HONEY("Мёд", accent = Color(0xFF8A6000), vertical = HoneyStripe),
    CINNAMON("Корица", accent = Color(0xFF8A4B2A)),
    CHERRY("Вишня", accent = Color(0xFF9D2F3B)),
    RASPBERRY("Малина", accent = Color(0xFFA62F5C)),
    PLUM("Слива", accent = Color(0xFF7D3F66)),
    AUTUMN("Осень", accent = Color(0xFFB04A2C), horizontal = HoneyStripe),
    SUNSET("Закат", accent = Color(0xFFA62F5C), horizontal = OrangeStripe),
    ORCHARD("Вишнёвый сад", accent = Color(0xFF9D2F3B), horizontal = GreenStripe),
    IRIS_AND_HONEY("Ирис и мёд", accent = Color(0xFF4A5B9A), horizontal = HoneyStripe)
}

val LocalPaletteState = staticCompositionLocalOf<MutableState<CraftPalette>> { mutableStateOf(CraftPalette.IRIS) }

/** Accent color of the chosen palette. */
val accentColor: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalPaletteState.current.value.accent
