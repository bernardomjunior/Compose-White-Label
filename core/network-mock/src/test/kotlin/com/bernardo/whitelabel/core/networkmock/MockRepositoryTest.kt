package com.bernardo.whitelabel.core.networkmock

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class MockRepositoryTest {

    private fun repository(
        files: Map<String, String>,
        logger: RecordingLogger = RecordingLogger(),
        strict: Boolean = false,
    ) = MockRepository(source = FakeMockFileSource(files), parser = MockParser(), logger = logger, strict = strict)

    @Test
    fun loadsMocksFromTheRootAndNestedFoldersAtAnyDepth() = runTest {
        val repository = repository(
            files = mapOf(
                "root.json" to mockJson(url = "$BASE/root"),
                "users/get-user.json" to mockJson(url = "$BASE/user"),
                "folder1/folder1-1/folder1-1-1/some-mock.json" to mockJson(url = "$BASE/deep"),
                "a/b/c/d/e/deeper.json" to mockJson(url = "$BASE/deeper"),
            ),
        )

        assertEquals(
            expected = setOf(
                "root.json",
                "users/get-user.json",
                "folder1/folder1-1/folder1-1-1/some-mock.json",
                "a/b/c/d/e/deeper.json",
            ),
            actual = repository.mocks().map { it.path }.toSet(),
        )
    }

    @Test
    fun sameFileNameInDifferentFoldersDoesNotClash() = runTest {
        val repository = repository(
            files = mapOf(
                "users/get.json" to mockJson(url = "$BASE/users"),
                "orders/get.json" to mockJson(url = "$BASE/orders"),
            ),
        )

        assertEquals(
            expected = listOf("orders/get.json", "users/get.json"),
            actual = repository.mocks().map {
                it.path
            },
        )
    }

    @Test
    fun invalidFilesAreSkippedAndLogged() = runTest {
        val logger = RecordingLogger()
        val repository = repository(
            files = mapOf(
                "good.json" to mockJson(),
                "broken.json" to "{ nope",
                "body-file.json" to mockJson(response = """{ "statusCode": 200, "bodyFile": "x.json" }"""),
                "path-only.json" to mockJson(url = "/users"),
            ),
            logger = logger,
        )

        assertEquals(expected = listOf("good.json"), actual = repository.mocks().map { it.path })
        assertEquals(expected = 3, actual = logger.warnings.size)
        assertTrue(logger.warnings.any { "broken.json" in it })
        assertTrue(logger.warnings.any { "body-file.json" in it && "bodyFile" in it })
        assertTrue(logger.warnings.any { "path-only.json" in it && "full URL" in it })
    }

    @Test
    fun strictModeThrowsWithEveryError() = runTest {
        val repository = repository(
            files = mapOf("a.json" to "{", "b.json" to """{ "method": "GET" }""", "ok.json" to mockJson()),
            strict = true,
        )

        val exception = assertFailsWith<InvalidMockFilesException> { repository.mocks() }
        assertEquals(expected = 2, actual = exception.errors.size)
    }

    @Test
    fun disabledAndHiddenFilesAreSkipped() = runTest {
        val repository = repository(
            files = mapOf(
                "off.json" to mockJson(extra = """"enabled": false"""),
                ".hidden/mock.json" to mockJson(),
                "on.json" to mockJson(),
            ),
        )

        assertEquals(expected = listOf("on.json"), actual = repository.mocks().map { it.path })
    }

    @Test
    fun filesAreLoadedOnceAndCached() = runTest {
        val source = FakeMockFileSource(mapOf("a.json" to mockJson()))
        val repository = MockRepository(source = source, parser = MockParser(), logger = RecordingLogger())

        repository.mocks()
        repository.mocks()

        assertEquals(expected = 1, actual = source.listCalls)
        assertEquals(expected = 1, actual = source.readCalls)
    }
}
