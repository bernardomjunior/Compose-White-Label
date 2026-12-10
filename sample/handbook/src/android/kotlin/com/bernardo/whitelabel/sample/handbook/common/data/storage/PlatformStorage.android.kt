package com.bernardo.whitelabel.sample.handbook.common.data.storage

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.bernardo.whitelabel.core.common.coroutines.DispatcherProvider
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

internal actual val platformStorageModule = module {
    single<HandbookDatabase> {
        val context = androidContext()
        Room.databaseBuilder<HandbookDatabase>(
            context = context,
            name = context.getDatabasePath(DATABASE_FILE_NAME).absolutePath,
        )
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(get<DispatcherProvider>().io)
            .build()
    }
    single<DataStore<Preferences>> {
        val context = androidContext()
        createSettingsDataStore { context.filesDir.resolve(SETTINGS_FILE_NAME).absolutePath }
    }
}
