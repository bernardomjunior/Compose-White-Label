package com.bernardo.whitelabel.sample.handbook.di

import com.bernardo.whitelabel.core.brand.BrandConfig
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.network.NetworkClient
import com.bernardo.whitelabel.core.network.NetworkMode
import com.bernardo.whitelabel.core.network.NetworkResult
import com.bernardo.whitelabel.core.network.get
import com.bernardo.whitelabel.sample.handbook.catalog.domain.CurriculumRepository
import com.bernardo.whitelabel.sample.handbook.catalog.domain.LessonModel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.LessonSummaryModel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.TrackModel
import com.bernardo.whitelabel.sample.handbook.common.domain.DataError
import kotlinx.coroutines.test.runTest
import org.koin.core.context.stopKoin
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * Runs the real flow (`initKoin`, mock engine, packaged handbook mock files) on the JVM.
 *
 * Mock code and mock files are part of the build only when `USE_MOCK_NETWORK=true`, so tests
 * exercising mock fixtures skip otherwise. Run with `USE_MOCK_NETWORK=true ./gradlew :sample:handbook:jvmTest`.
 */
class MockNetworkEndToEndTest {

    private val mockBuild = NetworkMode.USE_MOCK_NETWORK

    @AfterTest
    fun tearDown() = stopKoin()

    private class Api(private val client: NetworkClient, private val baseUrl: String) {
        suspend fun get(path: String, query: Map<String, String> = emptyMap()): NetworkResult<String> =
            client.get<String>(baseUrl = baseUrl, path = path, queryParams = query)
    }

    private fun startApi(): Api {
        val koin = initKoin().koin
        return Api(client = koin.get(), baseUrl = koin.get<BrandConfig>().apiBaseUrl)
    }

    @Test
    fun networkModeFollowsTheBuildEnvironment() {
        val requested = System.getenv("USE_MOCK_NETWORK").orEmpty().trim().equals(other = "true", ignoreCase = true)

        assertEquals(expected = requested, actual = NetworkMode.USE_MOCK_NETWORK)
    }

    @Test
    fun requestsWithoutAMockGetTheDefaultError() = runTest {
        if (!mockBuild) return@runTest

        val failure = assertIs<NetworkResult.Failure.Http>(startApi().get("/nonexistent-endpoint"))

        assertEquals(expected = 501, actual = failure.statusCode)
        assertTrue("Mock not available" in failure.body.orEmpty())
    }

    @Test
    fun handbookCurriculumTracksLessonsAndDetailsDecodeEndToEnd() = runTest {
        if (!mockBuild) return@runTest
        val koin = initKoin().koin
        val repository = koin.get<CurriculumRepository>()

        val tracks = assertIs<DataResult.Success<List<TrackModel>>>(repository.getTracks()).value
        val lessons = assertIs<DataResult.Success<List<LessonSummaryModel>>>(repository.getLessons()).value

        assertEquals(expected = 7, actual = tracks.size)
        assertEquals(expected = 14, actual = lessons.size)

        lessons.forEach { summary ->
            val detail = assertIs<DataResult.Success<LessonModel>>(
                value = repository.getLesson(summary.id),
                message = "Expected mock detail for ${summary.id}",
            ).value
            assertEquals(expected = summary.id, actual = detail.id)
            assertTrue(
                actual = detail.sections.isNotEmpty(),
                message = "Expected sections for ${summary.id}",
            )
        }
    }

    @Test
    fun handbookMissingLessonReturnsNotFoundAndTimeoutDemoTimesOut() = runTest {
        if (!mockBuild) return@runTest
        val koin = initKoin().koin
        val repository = koin.get<CurriculumRepository>()

        val notFound = assertIs<DataResult.Failure<DataError>>(repository.getLesson("does-not-exist"))
        assertEquals(expected = DataError.NotFound, actual = notFound.error)

        val timeout = assertIs<DataResult.Failure<DataError>>(repository.getLesson("timeout-demo"))
        assertEquals(expected = DataError.Network, actual = timeout.error)
    }
}
