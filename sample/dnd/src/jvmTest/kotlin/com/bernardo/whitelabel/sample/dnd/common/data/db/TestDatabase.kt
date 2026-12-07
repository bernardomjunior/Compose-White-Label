package com.bernardo.whitelabel.sample.dnd.common.data.db

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers

/**
 * The real Room database, in memory with the bundled SQLite driver. Queries run unconfined, right
 * where they are called. A test dispatcher would not do: Room waits on its own clock, which a
 * dispatcher outside the test's scheduler never advances, so the tests would hang.
 */
@Suppress("InjectDispatcher")
internal fun inMemoryDndDatabase(): DndDatabase = Room.inMemoryDatabaseBuilder<DndDatabase>()
    .setDriver(BundledSQLiteDriver())
    .setQueryCoroutineContext(Dispatchers.Unconfined)
    .build()
