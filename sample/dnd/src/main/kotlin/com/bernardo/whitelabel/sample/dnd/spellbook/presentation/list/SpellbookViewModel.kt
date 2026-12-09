package com.bernardo.whitelabel.sample.dnd.spellbook.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteModel
import com.bernardo.whitelabel.sample.dnd.common.domain.usecase.ObserveFavoriteIndexesUseCase
import com.bernardo.whitelabel.sample.dnd.common.domain.usecase.ToggleFavoriteUseCase
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellSchool
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.usecase.GetSpellsUseCase
import com.bernardo.whitelabel.sample.dnd.spellbook.presentation.SpellListState
import com.bernardo.whitelabel.sample.dnd.spellbook.presentation.SpellbookAction
import com.bernardo.whitelabel.sample.dnd.spellbook.presentation.SpellbookUiState
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Typing pauses this long before a search request is sent. */
internal const val SPELL_SEARCH_DEBOUNCE_MILLIS = 300L

/** Spell list: search by name (debounced), filter by level and school, mark favorites. */
class SpellbookViewModel(
    private val getSpells: GetSpellsUseCase,
    private val observeFavoriteIndexes: ObserveFavoriteIndexesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(SpellbookUiState())
    val state: StateFlow<SpellbookUiState> = _state.asStateFlow()

    private val query = MutableStateFlow("")
    private val level = MutableStateFlow<Int?>(null)
    private val school = MutableStateFlow<SpellSchool?>(null)
    private val retries = MutableStateFlow(0)

    init {
        viewModelScope.launch { loadOnChanges() }
        viewModelScope.launch {
            observeFavoriteIndexes(FavoriteKind.Spell).collect { indexes ->
                _state.update { it.copy(favorites = indexes) }
            }
        }
    }

    fun onAction(action: SpellbookAction) {
        when (action) {
            is SpellbookAction.QueryChanged -> {
                _state.update { it.copy(query = action.query) }
                query.value = action.query
            }

            is SpellbookAction.LevelSelected -> {
                _state.update { it.copy(level = action.level) }
                level.value = action.level
            }

            is SpellbookAction.SchoolSelected -> {
                _state.update { it.copy(school = action.school) }
                school.value = action.school
            }

            is SpellbookAction.ToggleFavorite -> {
                val spell = action.spell
                val isFavorite = spell.index in _state.value.favorites
                viewModelScope.launch {
                    toggleFavorite(
                        ToggleFavoriteUseCase.Params(
                            favorite = FavoriteModel(
                                kind = FavoriteKind.Spell,
                                index = spell.index,
                                name = spell.name,
                                level = spell.level,
                            ),
                            isFavorite = isFavorite,
                        ),
                    )
                }
            }

            SpellbookAction.Retry -> retries.update { it + 1 }
        }
    }

    @OptIn(FlowPreview::class)
    private suspend fun loadOnChanges() {
        // Clearing the search applies at once; typing waits for a pause.
        val debouncedQuery = query.debounce { if (it.isBlank()) 0L else SPELL_SEARCH_DEBOUNCE_MILLIS }
        combine(
            flow = debouncedQuery,
            flow2 = level,
            flow3 = school,
            flow4 = retries,
        ) { text, lvl, sch, _ -> Triple(first = text, second = lvl, third = sch) }
            .collectLatest { (text, lvl, sch) ->
                _state.update { it.copy(list = SpellListState.Loading) }
                val result = getSpells(GetSpellsUseCase.Params(query = text, level = lvl, school = sch))
                val list = when (result) {
                    is DataResult.Success ->
                        if (result.value.isEmpty()) SpellListState.Empty else SpellListState.Content(result.value)

                    is DataResult.Failure -> SpellListState.Error(result.error)
                }
                _state.update { it.copy(list = list) }
            }
    }
}
