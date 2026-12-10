package com.bernardo.whitelabel.sample.handbook.common.data.storage

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import com.bernardo.whitelabel.sample.handbook.common.data.cache.CachedResponseDao
import com.bernardo.whitelabel.sample.handbook.common.data.cache.CachedResponseEntity

/**
 * Android Handbook's local Room database. Built per platform in `platformStorageModule`.
 *
 * Version history: 1 = `cached_responses` table (schemas in `sample/handbook/schemas/`).
 */
@Database(
    entities = [CachedResponseEntity::class],
    version = 1,
    exportSchema = true,
)
@ConstructedBy(HandbookDatabaseConstructor::class)
internal abstract class HandbookDatabase : RoomDatabase() {
    abstract fun cachedResponseDao(): CachedResponseDao
}

// Room's compiler generates the actual objects for each target.
@Suppress("KotlinNoActualForExpect", "EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
internal expect object HandbookDatabaseConstructor : RoomDatabaseConstructor<HandbookDatabase> {
    override fun initialize(): HandbookDatabase
}
