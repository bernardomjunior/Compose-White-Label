package com.bernardo.whitelabel.sample.handbook.theme

import androidx.compose.ui.text.font.FontFamily
import com.bernardo.whitelabel.core.ui.theme.BrandFonts

/**
 * Typography families of [HandbookBrand]: clean native sans-serif for crisp UI and prose across
 * Android and Desktop. Code snippets in lessons use [FontFamily.Monospace].
 */
internal fun handbookBrandFonts(): BrandFonts = BrandFonts(
    heading = FontFamily.SansSerif,
    body = FontFamily.SansSerif,
    label = FontFamily.SansSerif,
)
