package com.bernardo.whitelabel.sample.handbook.catalog.domain.usecase

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.common.usecase.UseCase
import com.bernardo.whitelabel.sample.handbook.catalog.domain.CatalogModel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.CurriculumRepository
import com.bernardo.whitelabel.sample.handbook.catalog.domain.DifficultyLevel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.LessonSummaryModel
import com.bernardo.whitelabel.sample.handbook.common.domain.DataError
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

/**
 * Loads curriculum tracks and lessons, filtering lessons by [Params.trackId], [Params.difficulty],
 * and [Params.query] (case-insensitive match across title, summary, tags, and track title).
 */
class GetCatalogUseCase(private val repository: CurriculumRepository) :
    UseCase<GetCatalogUseCase.Params, DataResult<CatalogModel, DataError>> {

    data class Params(val query: String = "", val trackId: String? = null, val difficulty: DifficultyLevel? = null)

    override suspend fun invoke(params: Params): DataResult<CatalogModel, DataError> = coroutineScope {
        val tracksDeferred = async { repository.getTracks() }
        val lessonsDeferred = async { repository.getLessons() }
        val tracksResult = tracksDeferred.await()
        val lessonsResult = lessonsDeferred.await()

        when {
            tracksResult is DataResult.Failure -> tracksResult

            lessonsResult is DataResult.Failure -> lessonsResult

            tracksResult is DataResult.Success && lessonsResult is DataResult.Success -> {
                val trackTitles = tracksResult.value.associate { it.id to it.title }
                val needle = params.query.trim()
                val filtered = lessonsResult.value.filter { lesson ->
                    matchesTrack(lesson = lesson, trackId = params.trackId) &&
                        matchesDifficulty(lesson = lesson, difficulty = params.difficulty) &&
                        matchesQuery(
                            lesson = lesson,
                            trackTitle = trackTitles[lesson.trackId].orEmpty(),
                            needle = needle,
                        )
                }
                DataResult.Success(CatalogModel(tracks = tracksResult.value, lessons = filtered))
            }

            else -> DataResult.Failure(DataError.Unexpected)
        }
    }

    private fun matchesTrack(lesson: LessonSummaryModel, trackId: String?): Boolean =
        trackId == null || lesson.trackId == trackId

    private fun matchesDifficulty(lesson: LessonSummaryModel, difficulty: DifficultyLevel?): Boolean =
        difficulty == null || lesson.difficulty == difficulty

    private fun matchesQuery(lesson: LessonSummaryModel, trackTitle: String, needle: String): Boolean {
        if (needle.isEmpty()) return true
        return lesson.title.contains(other = needle, ignoreCase = true) ||
            lesson.summary.contains(other = needle, ignoreCase = true) ||
            trackTitle.contains(other = needle, ignoreCase = true) ||
            lesson.tags.any { tag -> tag.contains(other = needle, ignoreCase = true) }
    }
}
