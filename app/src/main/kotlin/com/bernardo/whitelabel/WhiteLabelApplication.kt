package com.bernardo.whitelabel

import android.app.Application
import com.bernardo.whitelabel.sample.dnd.di.initKoin
import org.koin.android.ext.koin.androidContext

/** Android application class. Starts the shared Koin setup. */
class WhiteLabelApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // androidContext gives the sample's storage (database, settings) the application context.
        initKoin().androidContext(this)
    }
}
