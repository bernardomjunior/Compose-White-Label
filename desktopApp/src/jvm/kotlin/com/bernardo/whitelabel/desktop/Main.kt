package com.bernardo.whitelabel.desktop

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.bernardo.whitelabel.core.brand.BrandConfig
import java.awt.Dimension

/** The size the window opens with: wide enough for the list and the detail side by side. */
private val InitialSize = DpSize(width = 1200.dp, height = 800.dp)

/** The smallest the window can be made: a small phone, below which the layout would break. */
private val MinimumSize = DpSize(width = 400.dp, height = 600.dp)

/**
 * Desktop (Windows and Linux) entry point. Kept thin: all UI and setup live in the active
 * `:sample:*` module.
 */
fun main() {
    val brand = startSampleKoin().koin.get<BrandConfig>()
    application {
        val windowState = rememberWindowState(size = InitialSize, position = WindowPosition(Alignment.Center))
        Window(
            onCloseRequest = ::exitApplication,
            state = windowState,
            title = brand.appName,
            icon = sampleWindowIcon?.invoke(),
        ) {
            LaunchedEffect(window) {
                // AWT measures windows in the same density-independent units as Compose.
                window.minimumSize = Dimension(MinimumSize.width.value.toInt(), MinimumSize.height.value.toInt())
            }
            SampleApp()
        }
    }
}
