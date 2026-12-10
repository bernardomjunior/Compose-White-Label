package com.bernardo.whitelabel.sample.handbook.catalog.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.handbook.catalog.domain.DifficultyLevel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.usecase.GetCatalogUseCase
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Typing pauses this long before filtering runs. */
internal const val SEARCH_DEBOUNCE_MILLIS = 300L

/** Curriculum catalog: debounced keyword search plus track and difficulty filtering. */
class CatalogViewModel(private val getCatalog: GetCatalogUseCase) : ViewModel() {

    private val _state = MutableStateFlow(CatalogUiState())
    val state: StateFlow<CatalogUiState> = _state.asStateFlow()

    private val query = MutableStateFlow("")
    private val selectedTrackId = MutableStateFlow<String?>(null)
    private val selectedDifficulty = MutableStateFlow<DifficultyLevel?>(null)
    private val retries = MutableStateFlow(0)

    init {
        viewModelScope.launch { loadOnChanges() }
    }

    fun onAction(action: CatalogAction) {
        when (action) {
            is CatalogAction.QueryChanged -> {
                _state.update { it.copy(query = action.query) }
                query.value = action.query
            }

            is CatalogAction.TrackSelected -> {
                _state.update { it.copy(selectedTrackId = action.trackId) }
                selectedTrackId.value = action.trackId
            }

            is CatalogAction.DifficultySelected -> {
                _state.update { it.copy(selectedDifficulty = action.difficulty) }
                selectedDifficulty.value = action.difficulty
            }

            CatalogAction.Retry -> retries.update { it + 1 }
        }
    }

    private data class Request(
        val query: String,
        val trackId: String?,
        val difficulty: DifficultyLevel?,
        val retry: Int,
    )

    @OptIn(FlowPreview::class)
    private suspend fun loadOnChanges() {
        val debouncedQuery = query.debounce { if (it.isBlank()) 0L else SEARCH_DEBOUNCE_MILLIS }
        combine(
            flow = debouncedQuery,
            flow2 = selectedTrackId,
            flow3 = selectedDifficulty,
            flow4 = retries,
        ) { text, trackId, difficulty, retry ->
            Request(query = text, trackId = trackId, difficulty = difficulty, retry = retry)
        }.collectLatest { request ->
            _state.update { it.copy(list = CatalogListState.Loading) }
            val result = getCatalog(
                GetCatalogUseCase.Params(
                    query = request.query,
                    trackId = request.trackId,
                    difficulty = request.difficulty,
                ),
            )
            when (result) {
                is DataResult.Success -> {
                    val catalog = result.value
                    val listState = if (catalog.lessons.isEmpty()) {
                        CatalogListState.Empty
                    } else {
                        CatalogListState.Content(catalog.lessons)
                    }
                    _state.update { it.copy(tracks = catalog.tracks, list = listState) }
                }

                is DataResult.Failure -> _state.update { it.copy(list = CatalogListState.Error(result.error)) }
            }
        }
    }
}
