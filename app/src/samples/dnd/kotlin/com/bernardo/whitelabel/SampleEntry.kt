package com.bernardo.whitelabel

import androidx.compose.runtime.Composable
import com.bernardo.whitelabel.sample.dnd.App
import com.bernardo.whitelabel.sample.dnd.di.initKoin
import org.koin.core.KoinApplication

/** Starts Koin for the D&D sample. */
internal fun startSampleKoin(): KoinApplication = initKoin()

/** Root composable of the D&D sample. */
@Composable
internal fun SampleApp(onDarkThemeChange: (Boolean) -> Unit = {}) {
    App(onDarkThemeChange = onDarkThemeChange)
}
