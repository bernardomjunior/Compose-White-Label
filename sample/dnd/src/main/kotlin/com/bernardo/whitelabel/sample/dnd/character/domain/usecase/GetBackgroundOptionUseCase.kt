package com.bernardo.whitelabel.sample.dnd.character.domain.usecase

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.common.usecase.UseCase
import com.bernardo.whitelabel.sample.dnd.character.domain.BackgroundOptionModel
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterOptionsRepository
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError

/** Loads the details of one background option by its API index. */
class GetBackgroundOptionUseCase(private val repository: CharacterOptionsRepository) :
    UseCase<String, DataResult<BackgroundOptionModel, DataError>> {
    override suspend fun invoke(params: String): DataResult<BackgroundOptionModel, DataError> =
        repository.background(params)
}
