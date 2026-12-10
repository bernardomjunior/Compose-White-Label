package com.bernardo.whitelabel.desktop

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import com.bernardo.whitelabel.sample.handbook.App
import com.bernardo.whitelabel.sample.handbook.di.initKoin
import com.bernardo.whitelabel.sample.handbook.handbookAppIcon
import org.koin.core.KoinApplication

/** Starts Koin for the Android Handbook sample. */
internal fun startSampleKoin(): KoinApplication = initKoin()

/** Window icon for Android Handbook. */
internal val sampleWindowIcon: (@Composable () -> Painter)? = { handbookAppIcon() }

/** Root composable of the Android Handbook sample. */
@Composable
internal fun SampleApp() {
    App()
}
