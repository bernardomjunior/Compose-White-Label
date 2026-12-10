package com.bernardo.whitelabel.sample.handbook.common

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.network.NetworkBody
import com.bernardo.whitelabel.core.network.NetworkClient
import com.bernardo.whitelabel.core.network.NetworkResult
import com.bernardo.whitelabel.sample.handbook.catalog.domain.CurriculumRepository
import com.bernardo.whitelabel.sample.handbook.catalog.domain.DifficultyLevel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.LessonModel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.LessonSectionModel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.LessonSummaryModel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.TrackModel
import com.bernardo.whitelabel.sample.handbook.common.data.cache.CachedResponseDao
import com.bernardo.whitelabel.sample.handbook.common.data.cache.CachedResponseEntity
import com.bernardo.whitelabel.sample.handbook.common.domain.DataError
import kotlin.reflect.KType

/** In-memory [CachedResponseDao] for common unit tests. */
internal class FakeCachedResponseDao : CachedResponseDao {
    private val entries = mutableMapOf<String, CachedResponseEntity>()

    override suspend fun get(cacheKey: String): CachedResponseEntity? = entries[cacheKey]

    override suspend fun put(entity: CachedResponseEntity) {
        entries[entity.cacheKey] = entity
    }

    override suspend fun clear() = entries.clear()
}

/**
 * Programmable [NetworkClient] for testing
 * [com.bernardo.whitelabel.sample.handbook.common.data.remote.LearningApi].
 */
internal class FakeNetworkClient(
    private val onGet: (path: String, queryParams: Map<String, String>) -> NetworkResult<String>,
) : NetworkClient {

    var getCalls: Int = 0
        private set

    @Suppress("UNCHECKED_CAST")
    override suspend fun <T> get(
        baseUrl: String,
        path: String,
        responseType: KType,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<T> {
        getCalls++
        return onGet(path, queryParams) as NetworkResult<T>
    }

    override suspend fun <T> post(
        baseUrl: String,
        path: String,
        responseType: KType,
        body: NetworkBody?,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<T> = error("POST not stubbed in FakeNetworkClient")

    override suspend fun <T> put(
        baseUrl: String,
        path: String,
        responseType: KType,
        body: NetworkBody?,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<T> = error("PUT not stubbed in FakeNetworkClient")

    override suspend fun <T> patch(
        baseUrl: String,
        path: String,
        responseType: KType,
        body: NetworkBody?,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<T> = error("PATCH not stubbed in FakeNetworkClient")

    override suspend fun <T> delete(
        baseUrl: String,
        path: String,
        responseType: KType,
        body: NetworkBody?,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<T> = error("DELETE not stubbed in FakeNetworkClient")

    override suspend fun head(
        baseUrl: String,
        path: String,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<Unit> = error("HEAD not stubbed in FakeNetworkClient")

    override suspend fun <T> options(
        baseUrl: String,
        path: String,
        responseType: KType,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<T> = error("OPTIONS not stubbed in FakeNetworkClient")
}

/** Programmable [CurriculumRepository] for use-case and ViewModel unit tests. */
internal class FakeCurriculumRepository(
    var tracksResult: DataResult<List<TrackModel>, DataError> = DataResult.Success(SampleCurriculum.tracks),
    var lessonsResult: DataResult<List<LessonSummaryModel>, DataError> = DataResult.Success(SampleCurriculum.lessons),
    var lessonResult: (String) -> DataResult<LessonModel, DataError> = { id ->
        SampleCurriculum.details[id]?.let { DataResult.Success(it) } ?: DataResult.Failure(DataError.NotFound)
    },
) : CurriculumRepository {
    var tracksCalls: Int = 0
        private set
    var lessonsCalls: Int = 0
        private set
    var lessonCalls: Int = 0
        private set

    override suspend fun getTracks(): DataResult<List<TrackModel>, DataError> {
        tracksCalls++
        return tracksResult
    }

    override suspend fun getLessons(): DataResult<List<LessonSummaryModel>, DataError> {
        lessonsCalls++
        return lessonsResult
    }

    override suspend fun getLesson(id: String): DataResult<LessonModel, DataError> {
        lessonCalls++
        return lessonResult(id)
    }
}

internal object SampleCurriculum {
    val kotlinTrack = TrackModel(
        id = "kotlin-for-android",
        title = "Kotlin for Android",
        summary = "Null safety and sealed types.",
        lessonCount = 1,
    )
    val composeTrack = TrackModel(
        id = "jetpack-compose",
        title = "Jetpack Compose",
        summary = "Declarative UI and state hoisting.",
        lessonCount = 2,
    )
    val tracks: List<TrackModel> = listOf(kotlinTrack, composeTrack)

    val nullSafetySummary = LessonSummaryModel(
        id = "kotlin-null-safety",
        trackId = "kotlin-for-android",
        title = "Null Safety & Safe Calls",
        summary = "Eliminate NullPointerExceptions at compile time.",
        difficulty = DifficultyLevel.BEGINNER,
        estimatedMinutes = 6,
        tags = listOf("kotlin", "null-safety"),
    )
    val stateHoistingSummary = LessonSummaryModel(
        id = "compose-state-hoisting",
        trackId = "jetpack-compose",
        title = "State Hoisting & UDF",
        summary = "Keep composables reusable by hoisting state.",
        difficulty = DifficultyLevel.INTERMEDIATE,
        estimatedMinutes = 8,
        tags = listOf("compose", "udf"),
    )
    val sideEffectsSummary = LessonSummaryModel(
        id = "compose-side-effects",
        trackId = "jetpack-compose",
        title = "Side Effects in Compose",
        summary = "LaunchedEffect and DisposableEffect explained.",
        difficulty = DifficultyLevel.ADVANCED,
        estimatedMinutes = 10,
        tags = listOf("compose", "coroutines"),
    )
    val lessons: List<LessonSummaryModel> = listOf(nullSafetySummary, stateHoistingSummary, sideEffectsSummary)

    val nullSafetyDetail = LessonModel(
        id = "kotlin-null-safety",
        trackId = "kotlin-for-android",
        trackTitle = "Kotlin for Android",
        title = "Null Safety & Safe Calls",
        summary = "Eliminate NullPointerExceptions at compile time.",
        difficulty = DifficultyLevel.BEGINNER,
        estimatedMinutes = 6,
        tags = listOf("kotlin", "null-safety"),
        sections = listOf(
            LessonSectionModel.Prose(heading = "Overview", body = "Kotlin types are non-null by default."),
            LessonSectionModel.Code(code = "val name = input ?: \"Guest\"", language = "kotlin", caption = "Elvis"),
        ),
    )

    val details: Map<String, LessonModel> = mapOf(nullSafetyDetail.id to nullSafetyDetail)
}
