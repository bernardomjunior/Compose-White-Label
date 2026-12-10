package com.bernardo.whitelabel.sample.handbook.catalog.data

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.network.NetworkResult
import com.bernardo.whitelabel.sample.handbook.HandbookCacheConfig
import com.bernardo.whitelabel.sample.handbook.catalog.domain.LessonModel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.TrackModel
import com.bernardo.whitelabel.sample.handbook.common.FakeCachedResponseDao
import com.bernardo.whitelabel.sample.handbook.common.FakeNetworkClient
import com.bernardo.whitelabel.sample.handbook.common.data.cache.OfflineTracker
import com.bernardo.whitelabel.sample.handbook.common.data.remote.LearningApi
import com.bernardo.whitelabel.sample.handbook.common.domain.DataError
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours

class CurriculumRepositoryImplTest {

    private val tracksJson = """
        {
          "tracks": [
            { "id": "kotlin-for-android", "title": "Kotlin for Android", "summary": "Basics", "lesson_count": 1 }
          ]
        }
    """.trimIndent()

    private val lessonJson = """
        {
          "id": "kotlin-null-safety",
          "track_id": "kotlin-for-android",
          "track_title": "Kotlin for Android",
          "title": "Null Safety",
          "summary": "Safe calls",
          "difficulty": "BEGINNER",
          "estimated_minutes": 6,
          "tags": ["kotlin"],
          "sections": [
            { "type": "prose", "heading": "Intro", "body": "Non-null by default." }
          ]
        }
    """.trimIndent()

    private fun ok(body: String): NetworkResult.Success<String> =
        NetworkResult.Success(data = body, statusCode = 200, headers = emptyMap())

    @Test
    fun fetchesLiveAndServesFreshCacheWithoutSecondNetworkCall() = runTest {
        var now = 1_000L
        val client = FakeNetworkClient { path, _ ->
            when (path) {
                "/tracks" -> ok(tracksJson)
                else -> NetworkResult.Failure.Http(statusCode = 404, body = null, headers = emptyMap())
            }
        }
        val offline = OfflineTracker()
        val repository = CurriculumRepositoryImpl(
            api = LearningApi(
                client = client,
                cache = FakeCachedResponseDao(),
                offline = offline,
                baseUrl = "https://api.androidhandbook.dev/v1",
                config = HandbookCacheConfig(enabled = true, timeToLive = 1.hours),
                now = { now },
            ),
        )

        val first = assertIs<DataResult.Success<List<TrackModel>>>(repository.getTracks())
        assertEquals(expected = 1, actual = client.getCalls)
        assertFalse(offline.isOffline.value)

        now += 10_000L
        val second = assertIs<DataResult.Success<List<TrackModel>>>(repository.getTracks())
        assertEquals(expected = first.value, actual = second.value)
        assertEquals(expected = 1, actual = client.getCalls)
    }

    @Test
    fun fallsBackToStaleCacheWhenOffline() = runTest {
        var now = 1_000L
        var online = true
        val client = FakeNetworkClient { _, _ ->
            if (online) {
                ok(lessonJson)
            } else {
                NetworkResult.Failure.Generic(IllegalStateException("no internet"))
            }
        }
        val offline = OfflineTracker()
        val repository = CurriculumRepositoryImpl(
            api = LearningApi(
                client = client,
                cache = FakeCachedResponseDao(),
                offline = offline,
                baseUrl = "https://api.androidhandbook.dev/v1",
                config = HandbookCacheConfig(enabled = true, timeToLive = 1.hours),
                now = { now },
            ),
        )

        assertIs<DataResult.Success<LessonModel>>(repository.getLesson("kotlin-null-safety"))

        now += 2.hours.inWholeMilliseconds
        online = false

        val fallback = assertIs<DataResult.Success<LessonModel>>(repository.getLesson("kotlin-null-safety"))
        assertTrue(offline.isOffline.value)
        assertEquals(expected = 2, actual = client.getCalls)
        assertEquals(expected = "Null Safety", actual = fallback.value.title)
    }

    @Test
    fun returnsNetworkErrorWhenOfflineWithoutCacheOrBundle() = runTest {
        val client = FakeNetworkClient { _, _ ->
            NetworkResult.Failure.Timeout(IllegalStateException("timeout"))
        }
        val offline = OfflineTracker()
        val repository = CurriculumRepositoryImpl(
            api = LearningApi(
                client = client,
                cache = FakeCachedResponseDao(),
                offline = offline,
                baseUrl = "https://api.androidhandbook.dev/v1",
                config = HandbookCacheConfig(enabled = true),
                now = { 1_000L },
            ),
            bundled = { null },
        )

        val failure = assertIs<DataResult.Failure<DataError>>(repository.getTracks())

        assertEquals(expected = DataError.Network, actual = failure.error)
        assertTrue(offline.isOffline.value)
    }

    @Test
    fun usesBundledFallbackOnNetworkErrorWhileReportingOffline() = runTest {
        val client = FakeNetworkClient { _, _ ->
            NetworkResult.Failure.Generic(IllegalStateException("unreachable"))
        }
        val offline = OfflineTracker()
        val bundled = BundledCurriculumResponse(
            tracks = listOf(
                TrackResponse(
                    id = "kotlin-for-android",
                    title = "Kotlin for Android",
                    summary = "Basics",
                    lessonCount = 1,
                ),
            ),
            lessons = emptyList(),
        )
        val repository = CurriculumRepositoryImpl(
            api = LearningApi(
                client = client,
                cache = FakeCachedResponseDao(),
                offline = offline,
                baseUrl = "https://api.androidhandbook.dev/v1",
                config = HandbookCacheConfig(enabled = true),
                now = { 1_000L },
            ),
            bundled = { bundled },
        )

        val result = assertIs<DataResult.Success<List<TrackModel>>>(repository.getTracks())

        assertTrue(offline.isOffline.value)
        assertEquals(expected = 1, actual = result.value.size)
    }

    @Test
    fun notFoundNeverFallsBackToCacheOrBundle() = runTest {
        val client = FakeNetworkClient { _, _ ->
            NetworkResult.Failure.Http(statusCode = 404, body = null, headers = emptyMap())
        }
        val offline = OfflineTracker()
        val bundled = BundledCurriculumResponse(
            tracks = emptyList(),
            lessons = listOf(
                LessonResponse(
                    id = "kotlin-null-safety",
                    trackId = "kotlin-for-android",
                    trackTitle = "Kotlin for Android",
                    title = "Null Safety",
                    summary = "Safe calls",
                    difficulty = "BEGINNER",
                    estimatedMinutes = 6,
                    sections = emptyList(),
                ),
            ),
        )
        val repository = CurriculumRepositoryImpl(
            api = LearningApi(
                client = client,
                cache = FakeCachedResponseDao(),
                offline = offline,
                baseUrl = "https://api.androidhandbook.dev/v1",
                config = HandbookCacheConfig(enabled = true),
                now = { 1_000L },
            ),
            bundled = { bundled },
        )

        val failure = assertIs<DataResult.Failure<DataError>>(repository.getLesson("kotlin-null-safety"))

        assertEquals(expected = DataError.NotFound, actual = failure.error)
        assertFalse(offline.isOffline.value)
    }
}
