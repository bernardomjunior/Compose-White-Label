package com.bernardo.whitelabel.sample.handbook.common.data.remote

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.network.NetworkClient
import com.bernardo.whitelabel.core.network.NetworkResult
import com.bernardo.whitelabel.core.network.get
import com.bernardo.whitelabel.sample.handbook.HandbookCacheConfig
import com.bernardo.whitelabel.sample.handbook.common.data.cache.CachedResponseDao
import com.bernardo.whitelabel.sample.handbook.common.data.cache.CachedResponseEntity
import com.bernardo.whitelabel.sample.handbook.common.data.cache.OfflineTracker
import com.bernardo.whitelabel.sample.handbook.common.domain.DataError
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer

/**
 * Access to the Android Handbook API, shared by curriculum features, with a Room response cache.
 * Paths are relative to [baseUrl] (the brand's API base URL).
 *
 * How a GET is answered:
 * 1. A cached response younger than [HandbookCacheConfig.timeToLive] is used without hitting the network.
 * 2. Otherwise the API is requested. A valid response is cached and returned.
 * 3. If the API cannot be reached (or fails with a server error) and a cached response exists, the
 *    cached value is returned as fallback. A 404 is final and never replaced by cached data.
 *
 * Every network outcome is reported to [offline] so the UI can show the offline banner.
 */
internal class LearningApi(
    private val client: NetworkClient,
    private val cache: CachedResponseDao,
    private val offline: OfflineTracker,
    private val baseUrl: String,
    private val config: HandbookCacheConfig,
    private val now: () -> Long,
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun <T> get(
        path: String,
        query: Map<String, String>,
        serializer: KSerializer<T>,
    ): DataResult<T, DataError> {
        val key = cacheKey(path = path, query = query)
        val cached = if (config.enabled) cache.get(key) else null
        val fresh = cached
            ?.takeIf { now() - it.fetchedAt < config.timeToLive.inWholeMilliseconds }
            ?.let { decode(body = it.body, serializer = serializer) }

        return if (fresh != null) {
            DataResult.Success(fresh)
        } else {
            fetch(path = path, query = query, cached = cached, serializer = serializer)
        }
    }

    private suspend fun <T> fetch(
        path: String,
        query: Map<String, String>,
        cached: CachedResponseEntity?,
        serializer: KSerializer<T>,
    ): DataResult<T, DataError> =
        when (val result = client.get<String>(baseUrl = baseUrl, path = path, queryParams = query)) {
            is NetworkResult.Success -> {
                offline.report(false)
                val value = decode(body = result.data, serializer = serializer)
                if (value != null && config.enabled) {
                    val key = cacheKey(path = path, query = query)
                    cache.put(CachedResponseEntity(cacheKey = key, body = result.data, fetchedAt = now()))
                }
                if (value != null) DataResult.Success(value) else DataResult.Failure(DataError.Unexpected)
            }

            is NetworkResult.Failure -> {
                val error = result.toDataError()
                offline.report(error == DataError.Network)
                val fallback = cached
                    ?.takeIf { error != DataError.NotFound }
                    ?.let { decode(body = it.body, serializer = serializer) }
                if (fallback != null) DataResult.Success(fallback) else DataResult.Failure(error)
            }
        }

    private fun <T> decode(body: String, serializer: KSerializer<T>): T? = try {
        json.decodeFromString(deserializer = serializer, string = body)
    } catch (_: IllegalArgumentException) {
        // kotlinx.serialization's SerializationException is an IllegalArgumentException.
        null
    }
}

/** [LearningApi.get] with the serializer resolved from [T]. */
internal suspend inline fun <reified T> LearningApi.get(
    path: String,
    query: Map<String, String> = emptyMap(),
): DataResult<T, DataError> = get(path = path, query = query, serializer = serializer<T>())

/** Stable cache key for a request: the path plus query parameters sorted by key. */
internal fun cacheKey(path: String, query: Map<String, String>): String = if (query.isEmpty()) {
    path
} else {
    val encoded = query.entries
        .sortedBy { it.key }
        .joinToString(separator = "&") { (name, value) -> "$name=$value" }
    "$path?$encoded"
}
