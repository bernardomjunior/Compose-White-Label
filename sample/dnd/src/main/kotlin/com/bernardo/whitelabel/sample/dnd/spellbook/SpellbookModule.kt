package com.bernardo.whitelabel.sample.dnd.spellbook

import com.bernardo.whitelabel.sample.dnd.spellbook.data.SpellRepositoryImpl
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellRepository
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.usecase.GetSpellUseCase
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.usecase.GetSpellsUseCase
import com.bernardo.whitelabel.sample.dnd.spellbook.presentation.detail.SpellDetailViewModel
import com.bernardo.whitelabel.sample.dnd.spellbook.presentation.list.SpellbookViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Koin bindings of the spellbook feature. Included by `dndModule`. */
internal val spellbookModule = module {
    single<SpellRepository> { SpellRepositoryImpl(get()) }
    factoryOf(::GetSpellsUseCase)
    factoryOf(::GetSpellUseCase)
    viewModelOf(::SpellbookViewModel)
    viewModel { (index: String) ->
        SpellDetailViewModel(
            index = index,
            getSpell = get(),
            observeFavoriteIndexes = get(),
            toggleFavorite = get(),
        )
    }
}
