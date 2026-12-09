package com.bernardo.whitelabel.sample.dnd.common.data.remote

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.network.NetworkClient
import com.bernardo.whitelabel.core.network.NetworkResult
import com.bernardo.whitelabel.core.network.get
import com.bernardo.whitelabel.sample.dnd.DndCacheConfig
import com.bernardo.whitelabel.sample.dnd.common.data.cache.CachedResponseDao
import com.bernardo.whitelabel.sample.dnd.common.data.cache.CachedResponseEntity
import com.bernardo.whitelabel.sample.dnd.common.data.cache.OfflineTracker
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer

/**
 * Access to the D&D 5e API, shared by every feature, with a response cache. Paths are relative to
 * [baseUrl], the brand's API base URL (which already contains the ruleset path, for example `/api/2014`).
 *
 * How a GET is answered:
 * 1. A cached response younger than the time to live is used without touching the network.
 * 2. Otherwise the API is asked. A success is cached and returned.
 * 3. If the API cannot be reached (or answers with a server error) and an older cached response
 *    exists, that one is returned. A 404 is final: it is never replaced by cached data.
 *
 * Every outcome is reported to [offline], so the UI can show one "offline" banner.
 *
 * @property baseUrl the API's base URL, sent with every call.
 * @property origin scheme and host of the API (`https://host`), for resources the API serves
 * outside its versioned path, such as images.
 */
internal class SrdApi(
    private val client: NetworkClient,
    private val cache: CachedResponseDao,
    private val offline: OfflineTracker,
    private val baseUrl: String,
    private val config: DndCacheConfig,
    private val now: () -> Long,
) {
    val origin: String = originOf(baseUrl)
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

    /** Asks the API, caches a success, and falls back to [cached] when the API cannot be reached. */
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
                // Only a missing connection means "offline"; any answer from the server means we reached it.
                offline.report(error == DataError.Network)
                val fallback = cached
                    ?.takeIf { error != DataError.NotFound }
                    ?.let { decode(body = it.body, serializer = serializer) }
                if (fallback != null) DataResult.Success(fallback) else DataResult.Failure(error)
            }
        }

    /** Null when [body] is not valid for [serializer]. */
    private fun <T> decode(body: String, serializer: KSerializer<T>): T? = try {
        json.decodeFromString(deserializer = serializer, string = body)
    } catch (_: IllegalArgumentException) {
        // kotlinx.serialization's SerializationException is an IllegalArgumentException.
        null
    }
}

/** [SrdApi.get] with the serializer taken from the type. */
internal suspend inline fun <reified T> SrdApi.get(
    path: String,
    query: Map<String, String> = emptyMap(),
): DataResult<T, DataError> = get(path = path, query = query, serializer = serializer<T>())

/** Stable cache key for a request: the path and its query parameters in alphabetical order. */
internal fun cacheKey(path: String, query: Map<String, String>): String = if (query.isEmpty()) {
    path
} else {
    path + "?" + query.toSortedMap().entries.joinToString("&") { (name, value) -> "$name=$value" }
}

/** Scheme and host (and port) of [url]: `https://host/api/2014` becomes `https://host`. */
internal fun originOf(url: String): String {
    val schemeEnd = url.indexOf("://")
    if (schemeEnd < 0) return url.trimEnd('/')
    val pathStart = url.indexOf(char = '/', startIndex = schemeEnd + 3)
    return if (pathStart < 0) url else url.substring(startIndex = 0, endIndex = pathStart)
}

/** Number as the API expects it in a query: `1.0` becomes `1`, `0.25` stays `0.25`. */
internal fun Double.toQueryValue(): String = if (this % 1.0 == 0.0) toLong().toString() else toString()
