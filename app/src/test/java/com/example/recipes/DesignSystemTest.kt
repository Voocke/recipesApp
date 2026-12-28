package com.example.recipes

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.example.recipes.ui.components.WavyCutShape
import com.example.recipes.ui.theme.BakedMilk
import com.example.recipes.ui.theme.DottedBorderColor
import com.example.recipes.ui.theme.InkDark
import com.example.recipes.ui.theme.InkWashed
import com.example.recipes.ui.theme.PaperCream
import com.example.recipes.ui.theme.SageGreen
import com.example.recipes.ui.theme.ScotchTapeIvory
import com.example.recipes.ui.theme.StickerYellow
import com.example.recipes.ui.theme.TableclothStripe
import com.example.recipes.ui.theme.Terracotta
import com.example.recipes.ui.theme.accentColor
import org.junit.Assert.assertEquals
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
        assertEquals(Color(0xFF665F5B), InkWashed)

        // Scotch tape ivory (#EFECE1 with alpha 0.75)
        assertEquals(Color(0xBFEFECE1), ScotchTapeIvory)
    }

    @Test
    fun whiteTextIsReadableOnAccent() {
        val contrast = 1.05f / (accentColor.luminance() + 0.05f)
        assertTrue("Contrast is $contrast", contrast >= 4.5f)
    }

    @Test
    fun secondaryTextIsReadableOnLightBackgrounds() {
        // The darkest place of the tablecloth is where two stripes cross
        val stripe = TableclothStripe.compositeOver(PaperCream)
        val crossing = TableclothStripe.compositeOver(stripe)
        for (background in listOf(PaperCream, BakedMilk, crossing)) {
            val contrast = (background.luminance() + 0.05f) / (InkWashed.luminance() + 0.05f)
            assertTrue("Contrast is $contrast", contrast >= 4.5f)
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
