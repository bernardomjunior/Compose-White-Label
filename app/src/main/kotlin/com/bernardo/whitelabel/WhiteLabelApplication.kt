package com.bernardo.whitelabel

import android.app.Application
import org.koin.android.ext.koin.androidContext

/** Android application class. Starts the active sample's Koin setup. */
class WhiteLabelApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // androidContext gives the sample's storage (database, settings) the application context.
        startSampleKoin().androidContext(this)
    }
}
