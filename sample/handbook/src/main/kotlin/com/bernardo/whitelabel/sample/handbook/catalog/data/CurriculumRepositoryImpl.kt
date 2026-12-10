package com.bernardo.whitelabel.sample.handbook.catalog.data

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.common.result.map
import com.bernardo.whitelabel.sample.handbook.catalog.domain.CurriculumRepository
import com.bernardo.whitelabel.sample.handbook.catalog.domain.LessonModel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.LessonSummaryModel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.TrackModel
import com.bernardo.whitelabel.sample.handbook.common.data.remote.LearningApi
import com.bernardo.whitelabel.sample.handbook.common.data.remote.get
import com.bernardo.whitelabel.sample.handbook.common.domain.DataError

/**
 * Curriculum repository backed by [LearningApi] (with Room response caching) and an optional
 * [BundledCurriculumSource] fallback when the remote API is unreachable and no cached response exists.
 */
internal class CurriculumRepositoryImpl(
    private val api: LearningApi,
    private val bundled: BundledCurriculumSource = BundledCurriculumSource { null },
) : CurriculumRepository {

    override suspend fun getTracks(): DataResult<List<TrackModel>, DataError> =
        when (val result = api.get<TrackListResponse>("/tracks").map { list -> list.tracks.map { it.toDomain() } }) {
            is DataResult.Success -> result

            is DataResult.Failure -> fallbackOnNetworkError(result = result) { bundle ->
                bundle.tracks.map { it.toDomain() }
            }
        }

    override suspend fun getLessons(): DataResult<List<LessonSummaryModel>, DataError> =
        when (val result = api.get<LessonListResponse>("/lessons").map { list -> list.lessons.map { it.toDomain() } }) {
            is DataResult.Success -> result

            is DataResult.Failure -> fallbackOnNetworkError(result = result) { bundle ->
                bundle.lessons.map { it.toSummary() }
            }
        }

    override suspend fun getLesson(id: String): DataResult<LessonModel, DataError> =
        when (val result = api.get<LessonResponse>("/lessons/$id").map { it.toDomain() }) {
            is DataResult.Success -> result

            is DataResult.Failure -> fallbackOnNetworkError(result = result) { bundle ->
                bundle.lessons.firstOrNull { it.id == id }?.toDomain()
            }
        }

    private suspend fun <T> fallbackOnNetworkError(
        result: DataResult.Failure<DataError>,
        extract: (BundledCurriculumResponse) -> T?,
    ): DataResult<T, DataError> {
        if (result.error != DataError.Network) return result
        val fallback = bundled.load()?.let(extract)
        return if (fallback != null) DataResult.Success(fallback) else result
    }
}
