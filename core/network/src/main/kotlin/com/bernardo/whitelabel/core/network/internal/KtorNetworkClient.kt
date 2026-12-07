package com.bernardo.whitelabel.core.network.internal

import com.bernardo.whitelabel.core.network.HttpMethod
import com.bernardo.whitelabel.core.network.NetworkBody
import com.bernardo.whitelabel.core.network.NetworkClient
import com.bernardo.whitelabel.core.network.NetworkConfig
import com.bernardo.whitelabel.core.network.NetworkRequest
import com.bernardo.whitelabel.core.network.NetworkResult
import com.bernardo.whitelabel.core.network.RequestInterceptor
import io.ktor.client.HttpClient
import io.ktor.client.plugins.timeout
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.content.TextContent
import io.ktor.http.isSuccess
import io.ktor.http.takeFrom
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import kotlin.reflect.KType
import kotlin.reflect.typeOf
import io.ktor.http.HttpMethod as KtorHttpMethod

/**
 * [NetworkClient] implemented with Ktor. It is the only place that knows about Ktor types.
 *
 * Responses are decoded here with kotlinx.serialization from the response text, so any
 * [KType] can be requested.
 */
internal class KtorNetworkClient(
    private val client: HttpClient,
    private val config: NetworkConfig,
    private val interceptors: List<RequestInterceptor>,
    private val json: Json,
) : NetworkClient {

    override suspend fun <T> get(
        baseUrl: String,
        path: String,
        responseType: KType,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<T> = execute(
        request = NetworkRequest(
            method = HttpMethod.GET,
            baseUrl = baseUrl,
            path = path,
            headers = headers,
            queryParams = queryParams,
            body = null,
            timeoutMillis = timeoutMillis,
        ),
        responseType = responseType,
    )

    override suspend fun <T> post(
        baseUrl: String,
        path: String,
        responseType: KType,
        body: NetworkBody?,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<T> = execute(
        request = NetworkRequest(
            method = HttpMethod.POST,
            baseUrl = baseUrl,
            path = path,
            headers = headers,
            queryParams = queryParams,
            body = body,
            timeoutMillis = timeoutMillis,
        ),
        responseType = responseType,
    )

    override suspend fun <T> put(
        baseUrl: String,
        path: String,
        responseType: KType,
        body: NetworkBody?,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<T> = execute(
        request = NetworkRequest(
            method = HttpMethod.PUT,
            baseUrl = baseUrl,
            path = path,
            headers = headers,
            queryParams = queryParams,
            body = body,
            timeoutMillis = timeoutMillis,
        ),
        responseType = responseType,
    )

    override suspend fun <T> patch(
        baseUrl: String,
        path: String,
        responseType: KType,
        body: NetworkBody?,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<T> = execute(
        request = NetworkRequest(
            method = HttpMethod.PATCH,
            baseUrl = baseUrl,
            path = path,
            headers = headers,
            queryParams = queryParams,
            body = body,
            timeoutMillis = timeoutMillis,
        ),
        responseType = responseType,
    )

    override suspend fun <T> delete(
        baseUrl: String,
        path: String,
        responseType: KType,
        body: NetworkBody?,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<T> = execute(
        request = NetworkRequest(
            method = HttpMethod.DELETE,
            baseUrl = baseUrl,
            path = path,
            headers = headers,
            queryParams = queryParams,
            body = body,
            timeoutMillis = timeoutMillis,
        ),
        responseType = responseType,
    )

    override suspend fun head(
        baseUrl: String,
        path: String,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<Unit> = execute(
        request = NetworkRequest(
            method = HttpMethod.HEAD,
            baseUrl = baseUrl,
            path = path,
            headers = headers,
            queryParams = queryParams,
            body = null,
            timeoutMillis = timeoutMillis,
        ),
        responseType = typeOf<Unit>(),
    )

    override suspend fun <T> options(
        baseUrl: String,
        path: String,
        responseType: KType,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<T> = execute(
        request = NetworkRequest(
            method = HttpMethod.OPTIONS,
            baseUrl = baseUrl,
            path = path,
            headers = headers,
            queryParams = queryParams,
            body = null,
            timeoutMillis = timeoutMillis,
        ),
        responseType = responseType,
    )

    /**
     * Sends [request] after the interceptors ran. Every verb function goes through here.
     *
     * The client never throws (only cancellation goes through): whatever the engine or an interceptor
     * throws becomes a [NetworkResult.Failure], so the catch is deliberately for every [Throwable].
     */
    @Suppress("TooGenericExceptionCaught")
    private suspend fun <T> execute(request: NetworkRequest, responseType: KType): NetworkResult<T> = try {
        val prepared = interceptors.fold(request) { current, interceptor -> interceptor.intercept(current) }
        val response = client.request { applyRequest(prepared) }
        response.toResult(responseType)
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (throwable: Throwable) {
        throwable.toFailure()
    }

    private suspend fun <T> HttpResponse.toResult(responseType: KType): NetworkResult<T> {
        val responseHeaders = headers.entries().associate { (name, values) -> name to values }

        return if (!status.isSuccess()) {
            NetworkResult.Failure.Http(
                statusCode = status.value,
                body = runCatching { bodyAsText() }.getOrNull(),
                headers = responseHeaders,
            )
        } else {
            try {
                @Suppress("UNCHECKED_CAST")
                val data = decode(responseType) as T
                NetworkResult.Success(data = data, statusCode = status.value, headers = responseHeaders)
            } catch (error: IllegalArgumentException) {
                // kotlinx.serialization reports a body that does not match the type with a
                // SerializationException, which is an IllegalArgumentException.
                NetworkResult.Failure.Serialization(error)
            }
        }
    }

    private suspend fun HttpResponse.decode(responseType: KType): Any? = when (responseType.classifier) {
        Unit::class -> Unit

        String::class -> bodyAsText()

        else -> json.decodeFromString(
            deserializer = json.serializersModule.serializer(responseType),
            string = bodyAsText(),
        )
    }

    private fun HttpRequestBuilder.applyRequest(request: NetworkRequest) {
        method = KtorHttpMethod.parse(request.method.name)

        val fullUrl = resolveUrl(baseUrl = request.baseUrl, path = request.path)
        url {
            takeFrom(fullUrl)
            request.queryParams.forEach { (name, value) -> parameters.append(name = name, value = value) }
        }

        // Per-request headers win over default headers, ignoring case.
        val defaults = config.defaultHeaders.filterKeys { name ->
            request.headers.keys.none { it.equals(other = name, ignoreCase = true) }
        }
        (defaults + request.headers).forEach { (name, value) -> header(key = name, value = value) }

        request.timeoutMillis?.let { millis -> timeout { requestTimeoutMillis = millis } }

        when (val body = request.body) {
            null, NetworkBody.Empty -> Unit

            is NetworkBody.Text -> setBody(
                TextContent(text = body.content, contentType = ContentType.parse(body.contentType)),
            )

            is NetworkBody.Json<*> -> setBody(
                TextContent(text = body.encode(json), contentType = ContentType.Application.Json),
            )
        }
    }
}

private fun <T> NetworkBody.Json<T>.encode(json: Json): String =
    json.encodeToString(serializer = serializer, value = value)

/** Joins [baseUrl] and [path] with exactly one slash between them. An empty [path] gives [baseUrl]. */
internal fun resolveUrl(baseUrl: String, path: String): String = when {
    path.isEmpty() -> baseUrl
    else -> baseUrl.trimEnd('/') + "/" + path.trimStart('/')
}
