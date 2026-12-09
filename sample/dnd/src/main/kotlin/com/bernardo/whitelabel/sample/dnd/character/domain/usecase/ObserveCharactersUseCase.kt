package com.bernardo.whitelabel.sample.dnd.character.domain.usecase

import com.bernardo.whitelabel.core.common.usecase.FlowUseCase
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterModel
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterRepository
import kotlinx.coroutines.flow.Flow

/** Observes all saved characters, newest first. */
class ObserveCharactersUseCase(private val repository: CharacterRepository) : FlowUseCase<Unit, List<CharacterModel>> {
    override fun invoke(params: Unit): Flow<List<CharacterModel>> = repository.observeAll()
}
