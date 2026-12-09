package com.bernardo.whitelabel.sample.dnd.bestiary.presentation.list

import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterBriefModel
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterSummaryModel
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError

/** Everything the monster list screen shows. */
data class BestiaryUiState(
    val query: String = "",
    val challengeRating: Double? = null,
    val list: MonsterListState = MonsterListState.Loading,
    /** API indexes of the monsters saved as favorites. */
    val favorites: Set<String> = emptySet(),
    /** Type, challenge rating and picture of the rows loaded so far, by API index. */
    val briefs: Map<String, MonsterBriefModel> = emptyMap(),
)

sealed interface MonsterListState {
    data object Loading : MonsterListState
    data class Content(val monsters: List<MonsterSummaryModel>) : MonsterListState
    data object Empty : MonsterListState
    data class Error(val error: DataError) : MonsterListState
}

sealed interface BestiaryAction {
    data class QueryChanged(val query: String) : BestiaryAction
    data class ChallengeRatingSelected(val challengeRating: Double?) : BestiaryAction

    /**
     * Shows only monsters of these challenge ratings (null: no such limit), instead of the single
     * rating filter. The encounter builder uses it to recommend monsters; an empty list shows nothing.
     */
    data class OnlyChallengeRatings(val ratings: List<Double>?) : BestiaryAction
    data class ToggleFavorite(val monster: MonsterSummaryModel) : BestiaryAction

    /** A row came into view: load its [MonsterBriefModel] if it is not loaded yet. */
    data class RowShown(val index: String) : BestiaryAction
    data object Retry : BestiaryAction
}
