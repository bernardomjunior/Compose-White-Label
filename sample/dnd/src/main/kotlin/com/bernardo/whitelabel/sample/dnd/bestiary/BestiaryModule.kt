package com.bernardo.whitelabel.sample.dnd.bestiary

import com.bernardo.whitelabel.sample.dnd.bestiary.data.MonsterRepositoryImpl
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterRepository
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.usecase.GetMonsterUseCase
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.usecase.GetMonstersUseCase
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.detail.MonsterDetailViewModel
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.list.BestiaryViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Koin bindings of the bestiary feature. Included by `dndModule`. */
internal val bestiaryModule = module {
    single<MonsterRepository> { MonsterRepositoryImpl(get()) }
    factoryOf(::GetMonstersUseCase)
    factoryOf(::GetMonsterUseCase)
    viewModelOf(::BestiaryViewModel)
    viewModel { (index: String) ->
        MonsterDetailViewModel(
            index = index,
            getMonster = get(),
            observeFavoriteIndexes = get(),
            toggleFavorite = get(),
        )
    }
}
