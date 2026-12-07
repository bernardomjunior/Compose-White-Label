package com.bernardo.whitelabel.core.network

import kotlin.reflect.KType
import kotlin.reflect.typeOf

/**
 * Entry point for all HTTP calls. Feature code depends only on this interface,
 * so the HTTP library (or a mock) can be replaced without changing callers.
 *
 * There is one function per HTTP verb. Prefer the reified helpers below, such as
 * `client.get<User>("https://api.example.com/v1", "/users/1")`, which pass `responseType` for you.
 *
 * In every function, `baseUrl` is the server (it is not configured anywhere else) and `path` is
 * joined to it; `path` is never a full URL. See [NetworkRequest] for the other parameters. The
 * response body is decoded as `responseType`.
 *
 * Implementations never throw for network, HTTP or decoding problems: they are returned as
 * [NetworkResult.Failure]. Only [kotlinx.coroutines.CancellationException] propagates.
 */
interface NetworkClient {

    suspend fun <T> get(
        baseUrl: String,
        path: String,
        responseType: KType,
        queryParams: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap(),
        timeoutMillis: Long? = null,
    ): NetworkResult<T>

    suspend fun <T> post(
        baseUrl: String,
        path: String,
        responseType: KType,
        body: NetworkBody? = null,
        queryParams: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap(),
        timeoutMillis: Long? = null,
    ): NetworkResult<T>

    suspend fun <T> put(
        baseUrl: String,
        path: String,
        responseType: KType,
        body: NetworkBody? = null,
        queryParams: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap(),
        timeoutMillis: Long? = null,
    ): NetworkResult<T>

    suspend fun <T> patch(
        baseUrl: String,
        path: String,
        responseType: KType,
        body: NetworkBody? = null,
        queryParams: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap(),
        timeoutMillis: Long? = null,
    ): NetworkResult<T>

    suspend fun <T> delete(
        baseUrl: String,
        path: String,
        responseType: KType,
        body: NetworkBody? = null,
        queryParams: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap(),
        timeoutMillis: Long? = null,
    ): NetworkResult<T>

    /** A HEAD response has no body, so there is no response type: read the status and headers. */
    suspend fun head(
        baseUrl: String,
        path: String,
        queryParams: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap(),
        timeoutMillis: Long? = null,
    ): NetworkResult<Unit>

    suspend fun <T> options(
        baseUrl: String,
        path: String,
        responseType: KType,
        queryParams: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap(),
        timeoutMillis: Long? = null,
    ): NetworkResult<T>
}

/** [NetworkClient.get] decoding the response body as [T]. */
suspend inline fun <reified T> NetworkClient.get(
    baseUrl: String,
    path: String,
    queryParams: Map<String, String> = emptyMap(),
    headers: Map<String, String> = emptyMap(),
    timeoutMillis: Long? = null,
): NetworkResult<T> = get(
    baseUrl = baseUrl,
    path = path,
    responseType = typeOf<T>(),
    queryParams = queryParams,
    headers = headers,
    timeoutMillis = timeoutMillis,
)

/** [NetworkClient.post] decoding the response body as [T]. */
suspend inline fun <reified T> NetworkClient.post(
    baseUrl: String,
    path: String,
    body: NetworkBody? = null,
    queryParams: Map<String, String> = emptyMap(),
    headers: Map<String, String> = emptyMap(),
    timeoutMillis: Long? = null,
): NetworkResult<T> = post(
    baseUrl = baseUrl,
    path = path,
    responseType = typeOf<T>(),
    body = body,
    queryParams = queryParams,
    headers = headers,
    timeoutMillis = timeoutMillis,
)

/** [NetworkClient.put] decoding the response body as [T]. */
suspend inline fun <reified T> NetworkClient.put(
    baseUrl: String,
    path: String,
    body: NetworkBody? = null,
    queryParams: Map<String, String> = emptyMap(),
    headers: Map<String, String> = emptyMap(),
    timeoutMillis: Long? = null,
): NetworkResult<T> = put(
    baseUrl = baseUrl,
    path = path,
    responseType = typeOf<T>(),
    body = body,
    queryParams = queryParams,
    headers = headers,
    timeoutMillis = timeoutMillis,
)

/** [NetworkClient.patch] decoding the response body as [T]. */
suspend inline fun <reified T> NetworkClient.patch(
    baseUrl: String,
    path: String,
    body: NetworkBody? = null,
    queryParams: Map<String, String> = emptyMap(),
    headers: Map<String, String> = emptyMap(),
    timeoutMillis: Long? = null,
): NetworkResult<T> = patch(
    baseUrl = baseUrl,
    path = path,
    responseType = typeOf<T>(),
    body = body,
    queryParams = queryParams,
    headers = headers,
    timeoutMillis = timeoutMillis,
)

/** [NetworkClient.delete] decoding the response body as [T]. */
suspend inline fun <reified T> NetworkClient.delete(
    baseUrl: String,
    path: String,
    body: NetworkBody? = null,
    queryParams: Map<String, String> = emptyMap(),
    headers: Map<String, String> = emptyMap(),
    timeoutMillis: Long? = null,
): NetworkResult<T> = delete(
    baseUrl = baseUrl,
    path = path,
    responseType = typeOf<T>(),
    body = body,
    queryParams = queryParams,
    headers = headers,
    timeoutMillis = timeoutMillis,
)

/** [NetworkClient.options] decoding the response body as [T]. */
suspend inline fun <reified T> NetworkClient.options(
    baseUrl: String,
    path: String,
    queryParams: Map<String, String> = emptyMap(),
    headers: Map<String, String> = emptyMap(),
    timeoutMillis: Long? = null,
): NetworkResult<T> = options(
    baseUrl = baseUrl,
    path = path,
    responseType = typeOf<T>(),
    queryParams = queryParams,
    headers = headers,
    timeoutMillis = timeoutMillis,
)
