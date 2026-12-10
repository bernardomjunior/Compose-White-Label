package com.bernardo.whitelabel.desktop

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import com.bernardo.whitelabel.sample.dnd.App
import com.bernardo.whitelabel.sample.dnd.di.initKoin
import org.koin.core.KoinApplication

/** Starts Koin for the D&D sample. */
internal fun startSampleKoin(): KoinApplication = initKoin()

/** Window icon for the D&D sample (uses the platform default). */
internal val sampleWindowIcon: (@Composable () -> Painter)? = null

/** Root composable of the D&D sample. */
@Composable
internal fun SampleApp() {
    App()
}
