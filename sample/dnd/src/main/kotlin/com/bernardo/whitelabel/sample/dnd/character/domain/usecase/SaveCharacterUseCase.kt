package com.bernardo.whitelabel.sample.dnd.character.domain.usecase

import com.bernardo.whitelabel.core.common.usecase.UseCase
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterModel
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterRepository

/** Saves a new character on the device and returns its id. */
class SaveCharacterUseCase(private val repository: CharacterRepository) : UseCase<CharacterModel, Long> {
    override suspend fun invoke(params: CharacterModel): Long = repository.save(params)
}
