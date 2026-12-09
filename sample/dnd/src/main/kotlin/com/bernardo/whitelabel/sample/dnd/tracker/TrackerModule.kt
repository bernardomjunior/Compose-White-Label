package com.bernardo.whitelabel.sample.dnd.tracker

import com.bernardo.whitelabel.sample.dnd.tracker.data.CombatRepositoryImpl
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatRepository
import com.bernardo.whitelabel.sample.dnd.tracker.domain.usecase.LoadCombatUseCase
import com.bernardo.whitelabel.sample.dnd.tracker.domain.usecase.SaveCombatUseCase
import com.bernardo.whitelabel.sample.dnd.tracker.presentation.TrackerViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** Koin bindings of the combat tracker feature. Included by `dndModule`. */
internal val trackerModule = module {
    single<CombatRepository> { CombatRepositoryImpl(get()) }
    factoryOf(::LoadCombatUseCase)
    factoryOf(::SaveCombatUseCase)
    // Written out because the ViewModel has a parameter with a default (the die roll).
    viewModel {
        TrackerViewModel(
            loadCombat = get(),
            saveCombat = get(),
            getMonster = get(),
            observeCharacters = get(),
        )
    }
}
