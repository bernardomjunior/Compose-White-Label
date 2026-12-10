package com.bernardo.whitelabel.sample.handbook.catalog.domain

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.handbook.common.domain.DataError

/** Read-only source of curriculum tracks and lessons. */
interface CurriculumRepository {
    suspend fun getTracks(): DataResult<List<TrackModel>, DataError>
    suspend fun getLessons(): DataResult<List<LessonSummaryModel>, DataError>
    suspend fun getLesson(id: String): DataResult<LessonModel, DataError>
}
