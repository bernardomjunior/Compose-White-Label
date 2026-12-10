package com.bernardo.whitelabel.sample.handbook.common.data.storage

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers

/**
 * The real Room database in memory with the bundled SQLite driver. Queries run unconfined so
 * tests never hang waiting on Room's internal clock.
 */
@Suppress("InjectDispatcher")
internal fun inMemoryHandbookDatabase(): HandbookDatabase = Room.inMemoryDatabaseBuilder<HandbookDatabase>()
    .setDriver(BundledSQLiteDriver())
    .setQueryCoroutineContext(Dispatchers.Unconfined)
    .build()
