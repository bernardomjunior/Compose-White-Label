package com.bernardo.whitelabel.sample.dnd.character.domain.usecase

import com.bernardo.whitelabel.core.common.usecase.UseCase
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterRepository

/** Deletes a saved character by its id. */
class DeleteCharacterUseCase(private val repository: CharacterRepository) : UseCase<Long, Unit> {
    override suspend fun invoke(params: Long) = repository.delete(params)
}
