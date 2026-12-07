package com.bernardo.whitelabel.core.networkmock

import com.bernardo.whitelabel.core.common.result.DataResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class MockMatcherTest {

    private val parser = MockParser()

    private fun mock(path: String, content: String): LoadedMock =
        assertIs<DataResult.Success<LoadedMock>>(parser.parse(path = path, content = content)).value

    private fun request(
        path: String = "/users",
        method: String = "GET",
        query: Map<String, List<String>> = emptyMap(),
    ) = MockRequestSnapshot(
        method = method,
        url = "$BASE$path",
        queryParams = query,
    )

    // The mocks are a vararg, so they stay positional.
    private fun match(request: MockRequestSnapshot, vararg mocks: LoadedMock) =
        MockMatcher.match(request = request, mocks = mocks.toList())

    private fun assertFound(expected: LoadedMock, result: MockMatch) {
        assertEquals(expected = expected, actual = assertIs<MockMatch.Found>(result).mock)
    }

    @Test
    fun exactUrlAndMethod() {
        val get = mock(path = "get.json", content = mockJson(url = "$BASE/users"))

        assertFound(expected = get, result = match(request("/users"), get))
        assertIs<MockMatch.NotFound>(match(request("/users/1"), get))
        assertIs<MockMatch.NotFound>(match(request(path = "/users", method = "POST"), get))
        assertFound(expected = get, result = match(request(path = "/users", method = "get"), get))
    }

    @Test
    fun urlsWithPlaceholdersAreTemplates() {
        val template = mock(path = "template.json", content = mockJson(url = "$BASE/users/{id}/posts"))

        assertFound(expected = template, result = match(request("/users/7/posts"), template))
        assertIs<MockMatch.NotFound>(match(request("/users/7"), template))
        assertIs<MockMatch.NotFound>(match(request("/users//posts"), template))
    }

    @Test
    fun urlsWithAnotherHostDoNotMatch() {
        val other = mock(path = "other.json", content = mockJson(url = "https://other.example.org/v1/users"))

        assertIs<MockMatch.NotFound>(match(request("/users"), other))
    }

    @Test
    fun declaredQueryParamsMustBePresentExtraOnesAreIgnored() {
        val paged = mock(path = "paged.json", content = mockJson(extraRequest = """"queryParams": { "page": "2" }"""))

        assertFound(
            expected = paged,
            result = match(request(query = mapOf("page" to listOf("2"), "size" to listOf("10"))), paged),
        )
        assertIs<MockMatch.NotFound>(match(request(query = mapOf("page" to listOf("1"))), paged))
        assertIs<MockMatch.NotFound>(match(request(), paged))
    }

    @Test
    fun exactUrlsWinOverTemplates() {
        val exact = mock(path = "exact.json", content = mockJson(url = "$BASE/users/1"))
        val template = mock(path = "template.json", content = mockJson(url = "$BASE/users/{id}"))

        assertFound(expected = exact, result = match(request("/users/1"), template, exact))
        assertFound(expected = template, result = match(request("/users/2"), template, exact))
    }

    @Test
    fun moreConstraintsWinWithTheSameUrlKind() {
        val plain = mock(path = "plain.json", content = mockJson())
        val withQuery = mock(
            path = "query.json",
            content = mockJson(extraRequest = """"queryParams": { "page": "1" }"""),
        )

        assertFound(
            expected = withQuery,
            result = match(request(query = mapOf("page" to listOf("1"))), plain, withQuery),
        )
        assertFound(expected = plain, result = match(request(), plain, withQuery))
    }

    @Test
    fun equallySpecificMocksResolveByPathWhateverTheOrder() {
        val first = mock(path = "a/mock.json", content = mockJson())
        val second = mock(path = "b/mock.json", content = mockJson())
        val expected = MockMatch.Found(mock = first, tied = listOf(second))

        assertEquals(expected = expected, actual = match(request(), first, second))
        assertEquals(expected = expected, actual = match(request(), second, first))
    }

    @Test
    fun disabledMocksNeverMatch() {
        val disabled = mock(path = "off.json", content = mockJson(extra = """"enabled": false"""))

        assertIs<MockMatch.NotFound>(match(request(), disabled))
    }
}
