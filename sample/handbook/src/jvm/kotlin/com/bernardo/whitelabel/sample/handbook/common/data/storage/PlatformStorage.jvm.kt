package com.bernardo.whitelabel.sample.handbook.common.data.storage

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import org.koin.dsl.module
import java.io.File

/** Per-user data folder of the Desktop app: `~/.android-handbook` on Linux, macOS and Windows. */
private fun dataDirectory(): File = File(System.getProperty("user.home"), ".android-handbook").apply { mkdirs() }

internal actual val platformStorageModule = module {
    single<DataStore<Preferences>> {
        createSettingsDataStore { File(dataDirectory(), SETTINGS_FILE_NAME).absolutePath }
    }
}
