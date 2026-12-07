package com.bernardo.whitelabel.core.network.internal

import com.bernardo.whitelabel.core.common.logging.AppLogger
import com.bernardo.whitelabel.core.network.HttpMethod
import com.bernardo.whitelabel.core.network.NetworkBody
import com.bernardo.whitelabel.core.network.NetworkConfig
import com.bernardo.whitelabel.core.network.NetworkResult
import com.bernardo.whitelabel.core.network.RequestInterceptor
import com.bernardo.whitelabel.core.network.delete
import com.bernardo.whitelabel.core.network.get
import com.bernardo.whitelabel.core.network.jsonBody
import com.bernardo.whitelabel.core.network.options
import com.bernardo.whitelabel.core.network.patch
import com.bernardo.whitelabel.core.network.post
import com.bernardo.whitelabel.core.network.put
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

class KtorNetworkClientTest {

    @Serializable
    private data class User(val id: Int, val name: String)

    private class TestConfig(override val defaultHeaders: Map<String, String> = emptyMap()) : NetworkConfig {
        override val connectTimeoutMillis: Long = 5_000
        override val requestTimeoutMillis: Long = 10_000
        override val loggingEnabled: Boolean = false
    }

    private object SilentLogger : AppLogger {
        override fun debug(tag: String, message: String) = Unit
        override fun info(tag: String, message: String) = Unit
        override fun warn(tag: String, message: String, throwable: Throwable?) = Unit
        override fun error(tag: String, message: String, throwable: Throwable?) = Unit
    }

    private val jsonHeaders = headersOf(name = HttpHeaders.ContentType, value = "application/json")

    /** Every call names its server; the trailing slash checks that joining it with a path is safe. */
    private val base = "https://api.example.com/v1/"

    private fun clientFor(
        config: NetworkConfig = TestConfig(),
        interceptors: List<RequestInterceptor> = emptyList(),
        handler: suspend io.ktor.client.engine.mock.MockRequestHandleScope.(HttpRequestData) ->
        io.ktor.client.request.HttpResponseData,
    ) = KtorNetworkClient(
        client = createHttpClient(engine = MockEngine(handler), config = config, logger = SilentLogger),
        config = config,
        interceptors = interceptors,
        json = Json { ignoreUnknownKeys = true },
    )

    @Test
    fun successDecodesTheBodyAndKeepsStatusAndHeaders() = runTest {
        val client = clientFor {
            respond(
                content = """{"id":1,"name":"Jane","extra":true}""",
                status = HttpStatusCode.OK,
                headers = jsonHeaders,
            )
        }

        val result = client.get<User>(baseUrl = base, path = "users/1")

        val success = assertIs<NetworkResult.Success<User>>(result)
        assertEquals(expected = User(id = 1, name = "Jane"), actual = success.data)
        assertEquals(expected = 200, actual = success.statusCode)
        assertEquals(expected = listOf("application/json"), actual = success.headers[HttpHeaders.ContentType])
    }

    @Test
    fun unitAndStringResponseTypesSkipJsonDecoding() = runTest {
        val client = clientFor { respond(content = "plain text", status = HttpStatusCode.OK) }

        val unit = client.delete<Unit>(baseUrl = base, path = "users/1")
        val text = client.get<String>(baseUrl = base, path = "users/1")

        assertEquals(expected = Unit, actual = assertIs<NetworkResult.Success<Unit>>(unit).data)
        assertEquals(expected = "plain text", actual = assertIs<NetworkResult.Success<String>>(text).data)
    }

    @Test
    fun everyCallGoesToItsOwnBaseUrl() = runTest {
        val urls = mutableListOf<String>()
        val client = clientFor { request ->
            urls += request.url.toString()
            respond(content = "{}", status = HttpStatusCode.OK)
        }

        client.get<String>(baseUrl = base, path = "/users")
        client.get<String>(baseUrl = "https://other.example.org", path = "/ping")

        assertEquals(
            expected = listOf("https://api.example.com/v1/users", "https://other.example.org/ping"),
            actual = urls,
        )
    }

    @Test
    fun queryParamsAreAppendedAndHeadersAreMergedWithRequestWinning() = runTest {
        lateinit var captured: HttpRequestData
        val config = TestConfig(defaultHeaders = mapOf("X-Brand" to "default", "Accept-Language" to "en"))
        val client = clientFor(config) { request ->
            captured = request
            respond(content = "{}", status = HttpStatusCode.OK)
        }

        client.get<String>(
            baseUrl = base,
            path = "users",
            headers = mapOf("x-brand" to "request"),
            queryParams = mapOf("page" to "2", "q" to "a b"),
        )

        assertEquals(expected = "2", actual = captured.url.parameters["page"])
        assertEquals(expected = "a b", actual = captured.url.parameters["q"])
        assertEquals(expected = listOf("request"), actual = captured.headers.getAll("X-Brand"))
        assertEquals(expected = "en", actual = captured.headers["Accept-Language"])
    }

    @Test
    fun jsonAndTextBodiesAreSentWithTheirContentType() = runTest {
        val bodies = mutableListOf<TextContent>()
        val client = clientFor { request ->
            bodies += request.body as TextContent
            respond(content = "{}", status = HttpStatusCode.OK)
        }

        client.post<String>(baseUrl = base, path = "users", body = jsonBody(User(id = 1, name = "Jane")))
        client.post<String>(
            baseUrl = base,
            path = "notes",
            body = NetworkBody.Text(content = "hello", contentType = "text/markdown"),
        )

        assertEquals(expected = """{"id":1,"name":"Jane"}""", actual = bodies[0].text)
        assertEquals(expected = "application/json", actual = bodies[0].contentType.toString())
        assertEquals(expected = "hello", actual = bodies[1].text)
        assertEquals(expected = "text/markdown", actual = bodies[1].contentType.toString())
    }

    @Test
    fun interceptorsRunInOrderBeforeTheCallIsSent() = runTest {
        lateinit var captured: HttpRequestData
        val first = RequestInterceptor { it.copy(headers = it.headers + ("X-Step" to "1")) }
        val second = RequestInterceptor { it.copy(headers = it.headers + ("X-Step" to "${it.headers["X-Step"]}2")) }
        val client = clientFor(interceptors = listOf(first, second)) { request ->
            captured = request
            respond(content = "{}", status = HttpStatusCode.OK)
        }

        client.get<String>(baseUrl = base, path = "users")

        assertEquals(expected = "12", actual = captured.headers["X-Step"])
    }

    @Test
    fun nonSuccessStatusBecomesAnHttpFailureWithTheBody() = runTest {
        val client = clientFor {
            respondError(status = HttpStatusCode.NotFound, content = """{"error":"missing"}""", headers = jsonHeaders)
        }

        val result = client.get<User>(baseUrl = base, path = "users/9")

        val failure = assertIs<NetworkResult.Failure.Http>(result)
        assertEquals(expected = 404, actual = failure.statusCode)
        assertEquals(expected = """{"error":"missing"}""", actual = failure.body)
    }

    @Test
    fun invalidJsonBecomesASerializationFailure() = runTest {
        val client = clientFor { respond(content = "not json", status = HttpStatusCode.OK, headers = jsonHeaders) }

        val result = client.get<User>(baseUrl = base, path = "users/1")

        assertIs<NetworkResult.Failure.Serialization>(result)
    }

    @Test
    fun timeoutExceptionsBecomeTimeoutFailures() = runTest {
        val requestTimeout =
            clientFor { throw HttpRequestTimeoutException(url = "https://api.example.com", timeoutMillis = 1_000) }
        val connectTimeout = clientFor { throw ConnectTimeoutException("connect timed out") }

        assertIs<NetworkResult.Failure.Timeout>(requestTimeout.get<String>(baseUrl = base, path = "a"))
        assertIs<NetworkResult.Failure.Timeout>(connectTimeout.get<String>(baseUrl = base, path = "a"))
    }

    @Test
    fun otherExceptionsBecomeNetworkFailures() = runTest {
        val client = clientFor { throw IllegalStateException("offline") }

        val result = client.get<String>(baseUrl = base, path = "a")

        assertIs<NetworkResult.Failure.Generic>(result)
    }

    @Test
    fun cancellationIsNotSwallowed() = runTest {
        val client = clientFor { throw CancellationException("cancelled") }

        assertFailsWith<CancellationException> {
            client.get<String>(baseUrl = base, path = "a")
        }
    }

    @Test
    fun everyVerbFunctionSendsItsMethod() = runTest {
        val methods = mutableListOf<String>()
        val client = clientFor { request ->
            methods += request.method.value
            respond(content = "", status = HttpStatusCode.OK)
        }

        client.get<Unit>(baseUrl = base, path = "a")
        client.post<Unit>(baseUrl = base, path = "a")
        client.put<Unit>(baseUrl = base, path = "a")
        client.patch<Unit>(baseUrl = base, path = "a")
        client.delete<Unit>(baseUrl = base, path = "a")
        client.head(baseUrl = base, path = "a")
        client.options<Unit>(baseUrl = base, path = "a")

        assertEquals(expected = HttpMethod.entries.map { it.name }, actual = methods)
    }

    @Test
    fun resolveUrlHandlesSlashesAndEmptyPaths() {
        assertEquals(expected = "https://a.test/v1/x", actual = resolveUrl(baseUrl = "https://a.test/v1", path = "x"))
        assertEquals(expected = "https://a.test/v1/x", actual = resolveUrl(baseUrl = "https://a.test/v1/", path = "/x"))
        assertEquals(expected = "https://a.test/v1", actual = resolveUrl(baseUrl = "https://a.test/v1", path = ""))
    }
}
