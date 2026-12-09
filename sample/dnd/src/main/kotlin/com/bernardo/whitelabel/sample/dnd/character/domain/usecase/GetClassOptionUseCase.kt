package com.bernardo.whitelabel.sample.dnd.character.domain.usecase

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.common.usecase.UseCase
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterOptionsRepository
import com.bernardo.whitelabel.sample.dnd.character.domain.ClassOptionModel
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError

/** Loads the details of one class option by its API index. */
class GetClassOptionUseCase(private val repository: CharacterOptionsRepository) :
    UseCase<String, DataResult<ClassOptionModel, DataError>> {
    override suspend fun invoke(params: String): DataResult<ClassOptionModel, DataError> =
        repository.characterClass(params)
}
