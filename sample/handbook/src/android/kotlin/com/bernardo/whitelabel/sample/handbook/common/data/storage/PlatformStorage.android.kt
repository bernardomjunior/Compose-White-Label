package com.bernardo.whitelabel.sample.handbook.common.data.storage

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

internal actual val platformStorageModule = module {
    single<DataStore<Preferences>> {
        val context = androidContext()
        createSettingsDataStore { context.filesDir.resolve(SETTINGS_FILE_NAME).absolutePath }
    }
}
