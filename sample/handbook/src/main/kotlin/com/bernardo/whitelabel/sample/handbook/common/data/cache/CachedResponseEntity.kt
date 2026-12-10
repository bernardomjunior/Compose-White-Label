package com.bernardo.whitelabel.sample.handbook.common.data.cache

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One cached API response: the raw JSON [body] of the request identified by [cacheKey]
 * (for example `/tracks` or `/lessons/kotlin-null-safety`), and when it was fetched.
 */
@Entity(tableName = "cached_responses")
internal data class CachedResponseEntity(
    @PrimaryKey val cacheKey: String,
    val body: String,
    /** Epoch milliseconds. */
    val fetchedAt: Long,
)
