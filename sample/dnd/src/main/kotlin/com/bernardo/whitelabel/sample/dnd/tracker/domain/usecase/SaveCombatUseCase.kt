package com.bernardo.whitelabel.sample.dnd.tracker.domain.usecase

import com.bernardo.whitelabel.core.common.usecase.UseCase
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatModel
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatRepository

/** Persists the current combat encounter on the device. */
class SaveCombatUseCase(private val repository: CombatRepository) : UseCase<CombatModel, Unit> {
    override suspend fun invoke(params: CombatModel) = repository.save(params)
}
