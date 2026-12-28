package com.example.recipes

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.example.recipes.ui.components.WavyCutShape
import com.example.recipes.ui.theme.BakedMilk
import com.example.recipes.ui.theme.CraftPalette
import com.example.recipes.ui.theme.DottedBorderColor
import com.example.recipes.ui.theme.InkDark
import com.example.recipes.ui.theme.InkWashed
import com.example.recipes.ui.theme.PaletteState
import com.example.recipes.ui.theme.PaperCream
import com.example.recipes.ui.theme.SageGreen
import com.example.recipes.ui.theme.ScotchTapeIvory
import com.example.recipes.ui.theme.StickerYellow
import com.example.recipes.ui.theme.Terracotta
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DesignSystemTest {

    @Test
    fun testPaletteColorValues() {
        assertEquals(Color(0xFFF9F6EE), PaperCream)
        assertEquals(Color(0xFFF0EAE1), BakedMilk)
        assertEquals(Color(0xFFB85032), Terracotta)
        assertEquals(Color(0xFF7A9A7E), SageGreen)
        assertEquals(Color(0xFFFEF7CD), StickerYellow)
        assertEquals(Color(0xFFD4C9BC), DottedBorderColor)
        assertEquals(Color(0xFF2C2523), InkDark)
        assertEquals(Color(0xFF7D7571), InkWashed)

        // Scotch tape ivory (#EFECE1 with alpha 0.75)
        assertEquals(Color(0xBFEFECE1), ScotchTapeIvory)
    }

    @Test
    fun paletteReturnsToNormalAfterLastSaturationLevel() {
        val state = PaletteState(CraftPalette.CORNFLOWER, saturation = 0)
        val normal = state.accent

        state.saturateMore()
        assertNotEquals(normal, state.accent)

        while (!state.isMostSaturated) state.saturateMore()
        state.saturateMore()
        assertEquals(normal, state.accent)
    }

    @Test
    fun whiteTextIsReadableOnEveryAccent() {
        CraftPalette.entries.forEach { palette ->
            val state = PaletteState(palette, saturation = 0)
            do {
                val contrast = 1.05f / (state.accent.luminance() + 0.05f)
                assertTrue("${palette.name}, level ${state.saturation}: $contrast", contrast >= 4.5f)
                state.saturateMore()
            } while (state.saturation != 0)
        }
    }

    @Test
    fun testWavyCutShapeConfiguration() {
        val shape = WavyCutShape(waveCount = 18, waveHeight = 12.dp)
        assertEquals(18, shape.waveCount)
        assertEquals(12.dp, shape.waveHeight)
        val identicalShape = WavyCutShape(waveCount = 18, waveHeight = 12.dp)
        assertEquals(identicalShape, shape)
        assertEquals(identicalShape.hashCode(), shape.hashCode())
    }
}
