package com.bernardo.whitelabel.sample.dnd.character.domain.usecase

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.common.usecase.UseCase
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterOptionModel
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterOptionsRepository
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError

/** Which list of character builder options to load. */
enum class CharacterOptionKind { Race, CharacterClass, Background }

/** Loads the list of races, classes, or backgrounds available to the character builder. */
class GetCharacterOptionsUseCase(private val repository: CharacterOptionsRepository) :
    UseCase<CharacterOptionKind, DataResult<List<CharacterOptionModel>, DataError>> {
    override suspend fun invoke(params: CharacterOptionKind): DataResult<List<CharacterOptionModel>, DataError> =
        when (params) {
            CharacterOptionKind.Race -> repository.races()
            CharacterOptionKind.CharacterClass -> repository.classes()
            CharacterOptionKind.Background -> repository.backgrounds()
        }
}
