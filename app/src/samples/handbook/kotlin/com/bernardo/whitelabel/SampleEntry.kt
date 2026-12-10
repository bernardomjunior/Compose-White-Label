package com.bernardo.whitelabel

import androidx.compose.runtime.Composable
import com.bernardo.whitelabel.sample.handbook.App
import com.bernardo.whitelabel.sample.handbook.di.initKoin
import org.koin.core.KoinApplication

/** Starts Koin for the Android Handbook sample. */
internal fun startSampleKoin(): KoinApplication = initKoin()

/** Root composable of the Android Handbook sample. */
@Composable
internal fun SampleApp(onDarkThemeChange: (Boolean) -> Unit = {}) {
    App(onDarkThemeChange = onDarkThemeChange)
}
