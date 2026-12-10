package com.bernardo.whitelabel.sample.handbook.theme

import com.bernardo.whitelabel.core.brand.BrandColorScheme
import com.bernardo.whitelabel.core.brand.BrandColors

/**
 * Brand configuration for **Android Handbook**: modern Material 3 Expressive developer palette
 * built around Android emerald-teal primaries, clean cool-slate surfaces, and Kotlin violet
 * accents.
 */
internal object HandbookBrand : HandbookBrandConfig {
    override val appName: String = "Android Handbook"

    override val apiBaseUrl: String = "https://api.androidhandbook.dev/v1"

    override val features: HandbookFeatures = HandbookFeatures(
        learn = true,
        practice = true,
        labs = true,
        saved = true,
        settings = true,
    )

    override val colors: BrandColors = BrandColors(
        light = BrandColorScheme(
            primary = 0xFF006B4D,
            onPrimary = 0xFFFFFFFF,
            primaryContainer = 0xFFA5F2D0,
            onPrimaryContainer = 0xFF002116,
            secondary = 0xFF476359,
            onSecondary = 0xFFFFFFFF,
            secondaryContainer = 0xFFCAE9DB,
            onSecondaryContainer = 0xFF042018,
            tertiary = 0xFF5A45B5,
            onTertiary = 0xFFFFFFFF,
            tertiaryContainer = 0xFFE5DEFF,
            onTertiaryContainer = 0xFF1A0063,
            background = 0xFFF5FBF7,
            onBackground = 0xFF171D1A,
            surface = 0xFFF5FBF7,
            onSurface = 0xFF171D1A,
            surfaceVariant = 0xFFDBE5DF,
            onSurfaceVariant = 0xFF3F4944,
            outline = 0xFF6F7974,
            outlineVariant = 0xFFBFC9C3,
            surfaceDim = 0xFFD5DBD7,
            surfaceBright = 0xFFF5FBF7,
            surfaceContainerLowest = 0xFFFFFFFF,
            surfaceContainerLow = 0xFFEFF5F1,
            surfaceContainer = 0xFFE9EFEB,
            surfaceContainerHigh = 0xFFE4EAE6,
            surfaceContainerHighest = 0xFFDEE4E0,
            inverseSurface = 0xFF2C322F,
            inverseOnSurface = 0xFFECF2EE,
            inversePrimary = 0xFF5CE0A8,
        ),
        dark = BrandColorScheme(
            primary = 0xFF5CE0A8,
            onPrimary = 0xFF003826,
            primaryContainer = 0xFF005139,
            onPrimaryContainer = 0xFFA5F2D0,
            secondary = 0xFFAECDC0,
            onSecondary = 0xFF1A352C,
            secondaryContainer = 0xFF304C42,
            onSecondaryContainer = 0xFFCAE9DB,
            tertiary = 0xFFC9BFFF,
            onTertiary = 0xFF2C1284,
            tertiaryContainer = 0xFF432D9B,
            onTertiaryContainer = 0xFFE5DEFF,
            background = 0xFF0F1513,
            onBackground = 0xFFDEE4E0,
            surface = 0xFF0F1513,
            onSurface = 0xFFDEE4E0,
            surfaceVariant = 0xFF3F4944,
            onSurfaceVariant = 0xFFBFC9C3,
            outline = 0xFF89938E,
            outlineVariant = 0xFF3F4944,
            surfaceDim = 0xFF0F1513,
            surfaceBright = 0xFF343B38,
            surfaceContainerLowest = 0xFF0A100E,
            surfaceContainerLow = 0xFF171D1A,
            surfaceContainer = 0xFF1B211E,
            surfaceContainerHigh = 0xFF252B28,
            surfaceContainerHighest = 0xFF303633,
            inverseSurface = 0xFFDEE4E0,
            inverseOnSurface = 0xFF2C322F,
            inversePrimary = 0xFF006B4D,
        ),
    )
}
