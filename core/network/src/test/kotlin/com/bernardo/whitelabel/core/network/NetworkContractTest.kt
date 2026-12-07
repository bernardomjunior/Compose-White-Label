package com.bernardo.whitelabel.core.network

import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlinx.serialization.serializer
import kotlin.reflect.KType
import kotlin.reflect.typeOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class NetworkContractTest {

    @Serializable
    private data class User(val id: Int, val name: String)

    private companion object {
        const val BASE = "https://api.example.com"
    }

    private class RecordingClient : NetworkClient {
        var lastRequest: NetworkRequest? = null
        var lastType: KType? = null

        @Suppress("UNCHECKED_CAST")
        private fun <T> record(request: NetworkRequest, responseType: KType): NetworkResult<T> {
            lastRequest = request
            lastType = responseType
            return NetworkResult.Success(data = Unit as T, statusCode = 204, headers = emptyMap())
        }

        override suspend fun <T> get(
            baseUrl: String,
            path: String,
            responseType: KType,
            queryParams: Map<String, String>,
            headers: Map<String, String>,
            timeoutMillis: Long?,
        ): NetworkResult<T> = record(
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
        ): NetworkResult<T> = record(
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
        ): NetworkResult<T> = record(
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
        ): NetworkResult<T> = record(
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
        ): NetworkResult<T> = record(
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
        ): NetworkResult<Unit> = record(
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
        ): NetworkResult<T> = record(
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
    }

    @Test
    fun reifiedHelpersForwardTheResponseType() = runTest {
        val client = RecordingClient()

        client.get<List<User>>(baseUrl = BASE, path = "/users")

        assertEquals(
            expected = NetworkRequest(method = HttpMethod.GET, baseUrl = BASE, path = "/users"),
            actual = client.lastRequest,
        )
        assertEquals(expected = typeOf<List<User>>(), actual = client.lastType)
    }

    private val client = RecordingClient()
    private val body = NetworkBody.Text("hello")
    private val query = mapOf("page" to "2")
    private val headers = mapOf("X-Client" to "app")

    private suspend fun assertSent(method: HttpMethod, sentBody: NetworkBody?, call: suspend () -> Unit) {
        call()
        assertEquals(
            expected = NetworkRequest(
                method = method,
                baseUrl = BASE,
                path = "/users",
                headers = headers,
                queryParams = query,
                body = sentBody,
                timeoutMillis = 500,
            ),
            actual = client.lastRequest,
        )
        assertEquals(expected = typeOf<Unit>(), actual = client.lastType)
    }

    @Test
    fun reifiedHelpersWithoutABodyForwardEveryArgument() = runTest {
        assertSent(method = HttpMethod.GET, sentBody = null) {
            client.get<Unit>(
                baseUrl = BASE,
                path = "/users",
                queryParams = query,
                headers = headers,
                timeoutMillis = 500,
            )
        }
        assertSent(method = HttpMethod.HEAD, sentBody = null) {
            client.head(baseUrl = BASE, path = "/users", queryParams = query, headers = headers, timeoutMillis = 500)
        }
        assertSent(method = HttpMethod.OPTIONS, sentBody = null) {
            client.options<Unit>(
                baseUrl = BASE,
                path = "/users",
                queryParams = query,
                headers = headers,
                timeoutMillis = 500,
            )
        }
    }

    @Test
    fun reifiedHelpersWithABodyForwardEveryArgument() = runTest {
        assertSent(method = HttpMethod.POST, sentBody = body) {
            client.post<Unit>(
                baseUrl = BASE,
                path = "/users",
                body = body,
                queryParams = query,
                headers = headers,
                timeoutMillis = 500,
            )
        }
        assertSent(method = HttpMethod.PUT, sentBody = body) {
            client.put<Unit>(
                baseUrl = BASE,
                path = "/users",
                body = body,
                queryParams = query,
                headers = headers,
                timeoutMillis = 500,
            )
        }
        assertSent(method = HttpMethod.PATCH, sentBody = body) {
            client.patch<Unit>(
                baseUrl = BASE,
                path = "/users",
                body = body,
                queryParams = query,
                headers = headers,
                timeoutMillis = 500,
            )
        }
        assertSent(method = HttpMethod.DELETE, sentBody = body) {
            client.delete<Unit>(
                baseUrl = BASE,
                path = "/users",
                body = body,
                queryParams = query,
                headers = headers,
                timeoutMillis = 500,
            )
        }
    }

    @Test
    fun requestDefaultsAreEmpty() {
        val request = NetworkRequest(method = HttpMethod.GET, baseUrl = BASE, path = "/health")

        assertEquals(expected = emptyMap(), actual = request.headers)
        assertEquals(expected = emptyMap(), actual = request.queryParams)
        assertEquals(expected = null, actual = request.body)
        assertEquals(expected = null, actual = request.timeoutMillis)
    }

    @Test
    fun jsonBodyUsesTheSerializerOfTheValueType() {
        val user = User(id = 1, name = "Jane")

        val body = jsonBody(user)

        assertIs<NetworkBody.Json<*>>(body)
        assertEquals(expected = user, actual = body.value)
        assertEquals(expected = serializer<User>().descriptor, actual = body.serializer.descriptor)
    }

    @Test
    fun failuresAreValuesOfNetworkResult() {
        val results: List<NetworkResult<Nothing>> = listOf(
            NetworkResult.Failure.Http(statusCode = 404, body = null, headers = emptyMap()),
            NetworkResult.Failure.Generic(RuntimeException("offline")),
            NetworkResult.Failure.Timeout(RuntimeException("slow")),
            NetworkResult.Failure.Serialization(RuntimeException("bad json")),
        )

        results.forEach { assertIs<NetworkResult.Failure>(it) }
    }
}
