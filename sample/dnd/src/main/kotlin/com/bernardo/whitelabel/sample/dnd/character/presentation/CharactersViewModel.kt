package com.bernardo.whitelabel.sample.dnd.character.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernardo.whitelabel.core.common.usecase.invoke
import com.bernardo.whitelabel.sample.dnd.character.domain.usecase.DeleteCharacterUseCase
import com.bernardo.whitelabel.sample.dnd.character.domain.usecase.ObserveCharacterUseCase
import com.bernardo.whitelabel.sample.dnd.character.domain.usecase.ObserveCharactersUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** The saved characters, newest first. */
class CharactersViewModel(observeCharacters: ObserveCharactersUseCase) : ViewModel() {

    val state: StateFlow<CharactersUiState> = observeCharacters()
        .map { characters ->
            if (characters.isEmpty()) CharactersUiState.Empty else CharactersUiState.Content(characters)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = CharactersUiState.Loading,
        )
}

/** One saved character. Deleting it turns the state to [CharacterSheetUiState.Missing]. */
class CharacterSheetViewModel(
    private val id: Long,
    observeCharacter: ObserveCharacterUseCase,
    private val deleteCharacter: DeleteCharacterUseCase,
) : ViewModel() {

    val state: StateFlow<CharacterSheetUiState> = observeCharacter(id)
        .map { character -> character?.let { CharacterSheetUiState.Content(it) } ?: CharacterSheetUiState.Missing }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = CharacterSheetUiState.Loading,
        )

    fun onAction(action: CharacterSheetAction) {
        when (action) {
            CharacterSheetAction.Delete -> viewModelScope.launch { deleteCharacter(id) }
        }
    }
}
