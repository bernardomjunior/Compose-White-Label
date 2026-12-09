package com.bernardo.whitelabel.sample.dnd.character

import com.bernardo.whitelabel.sample.dnd.character.data.CharacterOptionsRepositoryImpl
import com.bernardo.whitelabel.sample.dnd.character.data.CharacterRepositoryImpl
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterOptionsRepository
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterRepository
import com.bernardo.whitelabel.sample.dnd.character.domain.usecase.DeleteCharacterUseCase
import com.bernardo.whitelabel.sample.dnd.character.domain.usecase.GetBackgroundOptionUseCase
import com.bernardo.whitelabel.sample.dnd.character.domain.usecase.GetCharacterOptionsUseCase
import com.bernardo.whitelabel.sample.dnd.character.domain.usecase.GetClassOptionUseCase
import com.bernardo.whitelabel.sample.dnd.character.domain.usecase.GetRaceOptionUseCase
import com.bernardo.whitelabel.sample.dnd.character.domain.usecase.ObserveCharacterUseCase
import com.bernardo.whitelabel.sample.dnd.character.domain.usecase.ObserveCharactersUseCase
import com.bernardo.whitelabel.sample.dnd.character.domain.usecase.SaveCharacterUseCase
import com.bernardo.whitelabel.sample.dnd.character.presentation.CharacterSheetViewModel
import com.bernardo.whitelabel.sample.dnd.character.presentation.CharactersViewModel
import com.bernardo.whitelabel.sample.dnd.character.presentation.builder.CharacterBuilderViewModel
import com.bernardo.whitelabel.sample.dnd.common.data.db.DndDatabase
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import kotlin.time.Clock

/** Koin bindings of the character builder feature. Included by `dndModule`. */
internal val characterModule = module {
    single<CharacterRepository> {
        CharacterRepositoryImpl(
            dao = get<DndDatabase>().characterDao(),
            now = { Clock.System.now().toEpochMilliseconds() },
        )
    }
    single<CharacterOptionsRepository> { CharacterOptionsRepositoryImpl(get()) }
    factoryOf(::ObserveCharactersUseCase)
    factoryOf(::ObserveCharacterUseCase)
    factoryOf(::SaveCharacterUseCase)
    factoryOf(::DeleteCharacterUseCase)
    factoryOf(::GetCharacterOptionsUseCase)
    factoryOf(::GetRaceOptionUseCase)
    factoryOf(::GetClassOptionUseCase)
    factoryOf(::GetBackgroundOptionUseCase)
    viewModelOf(::CharactersViewModel)
    viewModelOf(::CharacterBuilderViewModel)
    viewModel { (id: Long) ->
        CharacterSheetViewModel(
            id = id,
            observeCharacter = get(),
            deleteCharacter = get(),
        )
    }
}
