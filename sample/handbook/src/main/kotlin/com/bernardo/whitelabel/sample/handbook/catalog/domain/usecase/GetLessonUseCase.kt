package com.bernardo.whitelabel.sample.handbook.catalog.domain.usecase

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.common.usecase.UseCase
import com.bernardo.whitelabel.sample.handbook.catalog.domain.CurriculumRepository
import com.bernardo.whitelabel.sample.handbook.catalog.domain.LessonModel
import com.bernardo.whitelabel.sample.handbook.common.domain.DataError

/** Loads the full content of one lesson by its ID. */
class GetLessonUseCase(private val repository: CurriculumRepository) :
    UseCase<String, DataResult<LessonModel, DataError>> {

    override suspend fun invoke(params: String): DataResult<LessonModel, DataError> = repository.getLesson(params)
}
