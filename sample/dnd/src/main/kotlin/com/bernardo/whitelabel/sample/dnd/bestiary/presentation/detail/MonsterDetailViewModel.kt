package com.bernardo.whitelabel.sample.dnd.bestiary.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.usecase.GetMonsterUseCase
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteModel
import com.bernardo.whitelabel.sample.dnd.common.domain.usecase.ObserveFavoriteIndexesUseCase
import com.bernardo.whitelabel.sample.dnd.common.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Stat block of one monster, identified by its API [index]. */
class MonsterDetailViewModel(
    private val index: String,
    private val getMonster: GetMonsterUseCase,
    private val observeFavoriteIndexes: ObserveFavoriteIndexesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<MonsterDetailUiState>(MonsterDetailUiState.Loading)
    val state: StateFlow<MonsterDetailUiState> = _state.asStateFlow()

    private var loading: Job? = null
    private var isFavorite = false

    init {
        load()
        viewModelScope.launch {
            observeFavoriteIndexes(FavoriteKind.Monster).collect { indexes ->
                isFavorite = index in indexes
                _state.update { current ->
                    if (current is MonsterDetailUiState.Content) current.copy(isFavorite = isFavorite) else current
                }
            }
        }
    }

    fun onAction(action: MonsterDetailAction) {
        when (action) {
            MonsterDetailAction.ToggleFavorite -> {
                val monster = (_state.value as? MonsterDetailUiState.Content)?.monster ?: return
                viewModelScope.launch {
                    toggleFavorite(
                        ToggleFavoriteUseCase.Params(
                            favorite = FavoriteModel(
                                kind = FavoriteKind.Monster,
                                index = monster.index,
                                name = monster.name,
                            ),
                            isFavorite = isFavorite,
                        ),
                    )
                }
            }

            MonsterDetailAction.Retry -> load()
        }
    }

    private fun load() {
        loading?.cancel()
        loading = viewModelScope.launch {
            _state.value = MonsterDetailUiState.Loading
            _state.value = when (val result = getMonster(index)) {
                is DataResult.Success -> MonsterDetailUiState.Content(monster = result.value, isFavorite = isFavorite)
                is DataResult.Failure -> MonsterDetailUiState.Error(result.error)
            }
        }
    }
}
