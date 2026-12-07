package com.bernardo.whitelabel.core.networkmock

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** Exercises the engine through a plain Ktor client, the way `:core:network` uses it. */
class MockEngineFactoryTest {

    private fun clientFor(files: Map<String, String>, logger: RecordingLogger = RecordingLogger()): HttpClient {
        val repository = MockRepository(source = FakeMockFileSource(files), parser = MockParser(), logger = logger)
        return HttpClient(MockEngineFactory(repository = repository, logger = logger).create())
    }

    @Test
    fun answersWithAnInlineJsonBody() = runTest {
        val client = clientFor(
            mapOf(
                "users/get-user.json" to mockJson(
                    url = "$BASE/users/{id}",
                    response = """
                        |{ "statusCode": 200, "headers": { "X-Mock": "yes" },
                        | "body": { "id": 1, "name": "Jane" } }
                    """.trimMargin(),
                ),
            ),
        )

        val response = client.get("$BASE/users/1")

        assertEquals(expected = HttpStatusCode.OK, actual = response.status)
        assertEquals(expected = """{"id":1,"name":"Jane"}""", actual = response.bodyAsText())
        assertEquals(expected = "yes", actual = response.headers["X-Mock"])
        assertEquals(expected = "application/json", actual = response.headers[HttpHeaders.ContentType])
    }

    @Test
    fun stringBodiesAreSentAsText() = runTest {
        val client =
            clientFor(
                mapOf(
                    "health.json" to mockJson(
                        url = "$BASE/health",
                        response = """{ "statusCode": 200, "body": "OK" }""",
                    ),
                ),
            )

        val response = client.get("$BASE/health")

        assertEquals(expected = "OK", actual = response.bodyAsText())
        assertEquals(expected = "text/plain", actual = response.headers[HttpHeaders.ContentType])
    }

    @Test
    fun nonSuccessStatusIsReturnedAsIs() = runTest {
        val client = clientFor(
            mapOf(
                "missing.json" to
                    mockJson(
                        url = "$BASE/users/9",
                        response = """{ "statusCode": 404, "body": { "error": "missing" } }""",
                    ),
            ),
        )

        val response = client.get("$BASE/users/9")

        assertEquals(expected = HttpStatusCode.NotFound, actual = response.status)
        assertEquals(expected = """{"error":"missing"}""", actual = response.bodyAsText())
    }

    @Test
    fun simulatedFailures() = runTest {
        fun failing(url: String, type: String) = """{ "method": "GET", "url": "$BASE$url", "failure": "$type" }"""

        val client = clientFor(
            mapOf(
                "timeout.json" to failing(url = "/slow", type = "timeout"),
                "offline.json" to failing(url = "/offline", type = "no-connection"),
                "malformed.json" to failing(url = "/broken", type = "malformed-response"),
            ),
        )

        assertFailsWith<HttpRequestTimeoutException> { client.get("$BASE/slow") }
        assertFailsWith<MockNoConnectionException> { client.get("$BASE/offline") }
        assertEquals(expected = "{ this is not valid json", actual = client.get("$BASE/broken").bodyAsText())
    }

    @Test
    fun noMatchingMockAnswersWithTheDefaultErrorAndIsLogged() = runTest {
        val logger = RecordingLogger()
        val client = clientFor(files = mapOf("a.json" to mockJson(url = "$BASE/a")), logger = logger)

        val response = client.get("$BASE/x?page=2")

        val message = "Mock not available: no mock file matches GET $BASE/x?page=2. " +
            "Add a .json file for this request under mocks/."
        assertEquals(expected = HttpStatusCode.NotImplemented, actual = response.status)
        assertEquals(expected = "application/json", actual = response.headers[HttpHeaders.ContentType])
        assertEquals(
            expected = """{"error":"mock_not_available","message":"$message"}""",
            actual = response.bodyAsText(),
        )
        assertTrue(message in logger.warnings)
    }

    @Test
    fun equallySpecificMocksAlwaysAnswerWithTheFirstPathAndWarn() = runTest {
        val logger = RecordingLogger()
        val client = clientFor(
            files = mapOf(
                "two/a.json" to mockJson(url = "$BASE/a", response = """{ "statusCode": 200, "body": "two" }"""),
                "one/a.json" to mockJson(url = "$BASE/a", response = """{ "statusCode": 200, "body": "one" }"""),
            ),
            logger = logger,
        )

        repeat(3) { assertEquals(expected = "one", actual = client.get("$BASE/a").bodyAsText()) }
        assertTrue(logger.warnings.any { "using one/a.json, ignoring two/a.json" in it })
    }

    @Test
    fun matchesOnMethodAndQueryParams() = runTest {
        val client = clientFor(
            mapOf(
                "login.json" to mockJson(
                    method = "POST",
                    url = "$BASE/login",
                    extraRequest = """"queryParams": { "v": "2" }""",
                    response = """{ "statusCode": 204 }""",
                ),
            ),
        )

        suspend fun login(version: String) = client.post("$BASE/login") { parameter(key = "v", value = version) }

        assertEquals(expected = HttpStatusCode.NoContent, actual = login("2").status)
        assertEquals(expected = HttpStatusCode.NotImplemented, actual = login("1").status)
        assertEquals(expected = HttpStatusCode.NotImplemented, actual = client.get("$BASE/login?v=2").status)
    }
}
