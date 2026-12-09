package com.bernardo.whitelabel.sample.dnd.character.domain.usecase

import com.bernardo.whitelabel.core.common.usecase.FlowUseCase
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterModel
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterRepository
import kotlinx.coroutines.flow.Flow

/** Observes one saved character by its id, or null when it does not exist. */
class ObserveCharacterUseCase(private val repository: CharacterRepository) : FlowUseCase<Long, CharacterModel?> {
    override fun invoke(params: Long): Flow<CharacterModel?> = repository.observe(params)
}
