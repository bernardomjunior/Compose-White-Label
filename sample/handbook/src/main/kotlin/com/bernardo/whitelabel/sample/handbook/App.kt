package com.bernardo.whitelabel.sample.handbook

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import com.bernardo.whitelabel.core.ui.theme.LocalBrandFonts
import com.bernardo.whitelabel.sample.handbook.generated.resources.Res
import com.bernardo.whitelabel.sample.handbook.generated.resources.ic_handbook_logo
import com.bernardo.whitelabel.sample.handbook.theme.handbookBrandFonts
import org.jetbrains.compose.resources.painterResource

/**
 * Root composable shared by every platform entry point. Koin must be started first (see `initKoin`).
 * Provides the brand's fonts and starts [HandbookApp].
 *
 * @param onDarkThemeChange told whether the app shows its dark theme, at the start and on every
 * change, for platforms that style system UI (status bar icons) to match.
 */
@Composable
fun App(modifier: Modifier = Modifier, onDarkThemeChange: (Boolean) -> Unit = {}) {
    CompositionLocalProvider(LocalBrandFonts provides handbookBrandFonts()) {
        HandbookApp(modifier = modifier, onDarkThemeChange = onDarkThemeChange)
    }
}

/** The Android Handbook icon painter, for platform window chrome (Desktop taskbar / title bar). */
@Composable
fun handbookAppIcon(): Painter = painterResource(Res.drawable.ic_handbook_logo)
