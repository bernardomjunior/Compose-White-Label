package com.bernardo.whitelabel.sample.dnd.bestiary.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.toBrief
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.usecase.GetMonsterUseCase
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.usecase.GetMonstersUseCase
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteModel
import com.bernardo.whitelabel.sample.dnd.common.domain.usecase.ObserveFavoriteIndexesUseCase
import com.bernardo.whitelabel.sample.dnd.common.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

/** Typing pauses this long before a search request is sent. */
internal const val SEARCH_DEBOUNCE_MILLIS = 300L

/** How many row details load at the same time. */
internal const val MAX_PARALLEL_BRIEFS = 4

/** Monster list: search by name (debounced), filter by challenge rating, mark favorites. */
class BestiaryViewModel(
    private val getMonsters: GetMonstersUseCase,
    private val getMonster: GetMonsterUseCase,
    private val observeFavoriteIndexes: ObserveFavoriteIndexesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(BestiaryUiState())
    val state: StateFlow<BestiaryUiState> = _state.asStateFlow()

    private val query = MutableStateFlow("")
    private val challengeRating = MutableStateFlow<Double?>(null)
    private val onlyRatings = MutableStateFlow<List<Double>?>(null)
    private val retries = MutableStateFlow(0)
    private val requestedBriefs = mutableSetOf<String>()
    private val briefPermits = Semaphore(MAX_PARALLEL_BRIEFS)

    init {
        viewModelScope.launch { loadOnChanges() }
        viewModelScope.launch {
            observeFavoriteIndexes(FavoriteKind.Monster).collect { indexes ->
                _state.update { it.copy(favorites = indexes) }
            }
        }
    }

    fun onAction(action: BestiaryAction) {
        when (action) {
            is BestiaryAction.QueryChanged -> {
                _state.update { it.copy(query = action.query) }
                query.value = action.query
            }

            is BestiaryAction.ChallengeRatingSelected -> {
                _state.update { it.copy(challengeRating = action.challengeRating) }
                challengeRating.value = action.challengeRating
            }

            is BestiaryAction.OnlyChallengeRatings -> onlyRatings.value = action.ratings

            is BestiaryAction.ToggleFavorite -> {
                val monster = action.monster
                val isFavorite = monster.index in _state.value.favorites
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

            is BestiaryAction.RowShown -> loadBrief(action.index)

            BestiaryAction.Retry -> retries.update { it + 1 }
        }
    }

    /**
     * The list only has names, so each row's type, challenge rating and picture come from its
     * detail. The detail is cached, so opening the monster later is instant (and works offline).
     * At most [MAX_PARALLEL_BRIEFS] details load at once, so a fast scroll does not flood the API.
     */
    private fun loadBrief(index: String) {
        if (!requestedBriefs.add(index)) return
        viewModelScope.launch {
            briefPermits.withPermit {
                when (val result = getMonster(index)) {
                    is DataResult.Success ->
                        _state.update { it.copy(briefs = it.briefs + (index to result.value.toBrief())) }

                    // Allow another try the next time the row is shown.
                    is DataResult.Failure -> requestedBriefs.remove(index)
                }
            }
        }
    }

    private data class Request(val text: String, val rating: Double?, val only: List<Double>?, val retry: Int)

    @OptIn(FlowPreview::class)
    private suspend fun loadOnChanges() {
        // Clearing the search applies at once; typing waits for a pause.
        val debouncedQuery = query.debounce { if (it.isBlank()) 0L else SEARCH_DEBOUNCE_MILLIS }
        combine(
            flow = debouncedQuery,
            flow2 = challengeRating,
            flow3 = onlyRatings,
            flow4 = retries,
        ) { text, rating, only, retry ->
            Request(text = text, rating = rating, only = only, retry = retry)
        }
            .collectLatest { (text, rating, only) ->
                _state.update { it.copy(list = MonsterListState.Loading) }
                val result = getMonsters(
                    GetMonstersUseCase.Params(query = text, challengeRating = rating, onlyRatings = only),
                )
                val list = when (result) {
                    is DataResult.Success ->
                        if (result.value.isEmpty()) MonsterListState.Empty else MonsterListState.Content(result.value)

                    is DataResult.Failure -> MonsterListState.Error(result.error)
                }
                _state.update { it.copy(list = list) }
            }
    }
}
