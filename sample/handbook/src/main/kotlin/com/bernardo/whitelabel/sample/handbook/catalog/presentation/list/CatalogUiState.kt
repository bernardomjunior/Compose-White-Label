package com.bernardo.whitelabel.sample.handbook.catalog.presentation.list

import com.bernardo.whitelabel.sample.handbook.catalog.domain.DifficultyLevel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.LessonSummaryModel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.TrackModel
import com.bernardo.whitelabel.sample.handbook.common.domain.DataError

/** UI state of the curriculum catalog screen. */
data class CatalogUiState(
    val query: String = "",
    val selectedTrackId: String? = null,
    val selectedDifficulty: DifficultyLevel? = null,
    val tracks: List<TrackModel> = emptyList(),
    val list: CatalogListState = CatalogListState.Loading,
)

/** Content state of the filtered lessons list inside [CatalogUiState]. */
sealed interface CatalogListState {
    data object Loading : CatalogListState
    data object Empty : CatalogListState
    data class Content(val lessons: List<LessonSummaryModel>) : CatalogListState
    data class Error(val error: DataError) : CatalogListState
}

/** User actions handled by [CatalogViewModel]. */
sealed interface CatalogAction {
    data class QueryChanged(val query: String) : CatalogAction
    data class TrackSelected(val trackId: String?) : CatalogAction
    data class DifficultySelected(val difficulty: DifficultyLevel?) : CatalogAction
    data object Retry : CatalogAction
}
