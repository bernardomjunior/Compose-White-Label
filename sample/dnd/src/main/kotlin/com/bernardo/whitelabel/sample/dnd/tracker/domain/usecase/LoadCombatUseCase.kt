package com.bernardo.whitelabel.sample.dnd.tracker.domain.usecase

import com.bernardo.whitelabel.core.common.usecase.UseCase
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatModel
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatRepository

/** Loads the saved combat encounter, or an empty one if none is stored. */
class LoadCombatUseCase(private val repository: CombatRepository) : UseCase<Unit, CombatModel> {
    override suspend fun invoke(params: Unit): CombatModel = repository.load()
}
