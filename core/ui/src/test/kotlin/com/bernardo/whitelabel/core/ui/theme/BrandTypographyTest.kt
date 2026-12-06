package com.bernardo.whitelabel.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontFamily
import kotlin.test.Test
import kotlin.test.assertEquals

class BrandTypographyTest {

    private val fonts = BrandFonts(
        heading = FontFamily.Serif,
        body = FontFamily.Monospace,
        label = FontFamily.SansSerif,
    )

    @Test
    fun eachGroupOfStylesGetsItsFamily() {
        val typography = Typography().withFonts(fonts)

        assertEquals(expected = fonts.heading, actual = typography.headlineMedium.fontFamily)
        assertEquals(expected = fonts.heading, actual = typography.titleLargeEmphasized.fontFamily)
        assertEquals(expected = fonts.body, actual = typography.bodyLarge.fontFamily)
        assertEquals(expected = fonts.body, actual = typography.bodyMediumEmphasized.fontFamily)
        assertEquals(expected = fonts.label, actual = typography.labelLarge.fontFamily)
        assertEquals(expected = fonts.label, actual = typography.labelSmallEmphasized.fontFamily)
    }

    @Test
    fun sizesAndWeightsAreKept() {
        val base = Typography()
        val typography = base.withFonts(fonts)

        assertEquals(expected = base.titleMedium.fontSize, actual = typography.titleMedium.fontSize)
        assertEquals(
            expected = base.titleMediumEmphasized.fontWeight,
            actual = typography.titleMediumEmphasized.fontWeight,
        )
        assertEquals(expected = base.bodyLarge.lineHeight, actual = typography.bodyLarge.lineHeight)
    }
}
