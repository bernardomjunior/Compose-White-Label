package com.bernardo.whitelabel.sample.dnd.spellbook.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteModel
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteRepository
import com.bernardo.whitelabel.sample.dnd.common.domain.observeIndexes
import com.bernardo.whitelabel.sample.dnd.common.domain.toggle
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellRepository
import com.bernardo.whitelabel.sample.dnd.spellbook.presentation.SpellDetailAction
import com.bernardo.whitelabel.sample.dnd.spellbook.presentation.SpellDetailUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Description of one spell, identified by its API [index]. */
class SpellDetailViewModel(
    private val index: String,
    private val repository: SpellRepository,
    private val favorites: FavoriteRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<SpellDetailUiState>(SpellDetailUiState.Loading)
    val state: StateFlow<SpellDetailUiState> = _state.asStateFlow()

    private var loading: Job? = null
    private var isFavorite = false

    init {
        load()
        viewModelScope.launch {
            favorites.observeIndexes(FavoriteKind.Spell).collect { indexes ->
                isFavorite = index in indexes
                _state.update { current ->
                    if (current is SpellDetailUiState.Content) current.copy(isFavorite = isFavorite) else current
                }
            }
        }
    }

    fun onAction(action: SpellDetailAction) {
        when (action) {
            SpellDetailAction.ToggleFavorite -> {
                val spell = (_state.value as? SpellDetailUiState.Content)?.spell ?: return
                viewModelScope.launch {
                    favorites.toggle(
                        favorite = FavoriteModel(
                            kind = FavoriteKind.Spell,
                            index = spell.index,
                            name = spell.name,
                            level = spell.level,
                        ),
                        isFavorite = isFavorite,
                    )
                }
            }

            SpellDetailAction.Retry -> load()
        }
    }

    private fun load() {
        loading?.cancel()
        loading = viewModelScope.launch {
            _state.value = SpellDetailUiState.Loading
            _state.value = when (val result = repository.spell(index)) {
                is DataResult.Success -> SpellDetailUiState.Content(spell = result.value, isFavorite = isFavorite)
                is DataResult.Failure -> SpellDetailUiState.Error(result.error)
            }
        }
    }
}
