package com.bernardo.whitelabel.sample.dnd.common.data

import com.bernardo.whitelabel.core.network.HttpMethod
import com.bernardo.whitelabel.core.network.NetworkBody
import com.bernardo.whitelabel.core.network.NetworkClient
import com.bernardo.whitelabel.core.network.NetworkRequest
import com.bernardo.whitelabel.core.network.NetworkResult
import com.bernardo.whitelabel.sample.dnd.DndCacheConfig
import com.bernardo.whitelabel.sample.dnd.common.data.cache.CachedResponseDao
import com.bernardo.whitelabel.sample.dnd.common.data.cache.CachedResponseEntity
import com.bernardo.whitelabel.sample.dnd.common.data.cache.OfflineTracker
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import kotlin.reflect.KType
import kotlin.reflect.typeOf

internal const val TEST_ORIGIN = "https://api.test"

/** An in-memory [CachedResponseDao]. */
internal class FakeCachedResponseDao : CachedResponseDao {
    val entries = mutableMapOf<String, CachedResponseEntity>()
    var reads = 0
        private set

    override suspend fun get(cacheKey: String): CachedResponseEntity? {
        reads++
        return entries[cacheKey]
    }

    override suspend fun put(entity: CachedResponseEntity) {
        entries[entity.cacheKey] = entity
    }

    override suspend fun clear() = entries.clear()
}

/** A [SrdApi] for tests: fake cache, clock under the test's control, caching on unless told otherwise. */
internal fun testSrdApi(
    client: NetworkClient,
    cache: CachedResponseDao = FakeCachedResponseDao(),
    offline: OfflineTracker = OfflineTracker(),
    config: DndCacheConfig = DndCacheConfig(),
    now: () -> Long = { 0L },
) = SrdApi(client = client, cache = cache, offline = offline, baseUrl = TEST_ORIGIN, config = config, now = now)

internal sealed interface FakeResponse {
    data class Ok(val body: String) : FakeResponse
    data class Status(val code: Int) : FakeResponse
    data object Timeout : FakeResponse
}

/**
 * Answers every request with [respond]. Like the real client, a `String` response type gets the
 * raw body and any other type is decoded from it.
 */
internal class FakeNetworkClient(private val respond: (NetworkRequest) -> FakeResponse) : NetworkClient {

    val requests = mutableListOf<NetworkRequest>()
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun <T> get(
        baseUrl: String,
        path: String,
        responseType: KType,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<T> =
        answer(NetworkRequest(HttpMethod.GET, baseUrl, path, headers, queryParams, null, timeoutMillis), responseType)

    override suspend fun <T> post(
        baseUrl: String,
        path: String,
        responseType: KType,
        body: NetworkBody?,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<T> =
        answer(NetworkRequest(HttpMethod.POST, baseUrl, path, headers, queryParams, body, timeoutMillis), responseType)

    override suspend fun <T> put(
        baseUrl: String,
        path: String,
        responseType: KType,
        body: NetworkBody?,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<T> =
        answer(NetworkRequest(HttpMethod.PUT, baseUrl, path, headers, queryParams, body, timeoutMillis), responseType)

    override suspend fun <T> patch(
        baseUrl: String,
        path: String,
        responseType: KType,
        body: NetworkBody?,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<T> =
        answer(NetworkRequest(HttpMethod.PATCH, baseUrl, path, headers, queryParams, body, timeoutMillis), responseType)

    override suspend fun <T> delete(
        baseUrl: String,
        path: String,
        responseType: KType,
        body: NetworkBody?,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<T> = answer(
        NetworkRequest(HttpMethod.DELETE, baseUrl, path, headers, queryParams, body, timeoutMillis),
        responseType,
    )

    override suspend fun head(
        baseUrl: String,
        path: String,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<Unit> = answer(
        NetworkRequest(HttpMethod.HEAD, baseUrl, path, headers, queryParams, null, timeoutMillis),
        typeOf<Unit>(),
    )

    override suspend fun <T> options(
        baseUrl: String,
        path: String,
        responseType: KType,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<T> = answer(
        NetworkRequest(HttpMethod.OPTIONS, baseUrl, path, headers, queryParams, null, timeoutMillis),
        responseType,
    )

    @Suppress("UNCHECKED_CAST")
    private fun <T> answer(request: NetworkRequest, responseType: KType): NetworkResult<T> {
        requests += request
        return when (val response = respond(request)) {
            is FakeResponse.Ok -> NetworkResult.Success(
                data = if (responseType == typeOf<String>()) {
                    response.body as T
                } else {
                    json.decodeFromString(serializer(responseType), response.body) as T
                },
                statusCode = 200,
                headers = emptyMap(),
            )

            is FakeResponse.Status -> NetworkResult.Failure.Http(response.code, null, emptyMap())

            FakeResponse.Timeout -> NetworkResult.Failure.Timeout(IllegalStateException("timeout"))
        }
    }
}
