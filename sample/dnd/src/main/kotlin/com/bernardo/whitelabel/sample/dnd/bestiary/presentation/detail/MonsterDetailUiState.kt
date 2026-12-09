package com.bernardo.whitelabel.sample.dnd.bestiary.presentation.detail

import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterModel
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError

sealed interface MonsterDetailUiState {
    data object Loading : MonsterDetailUiState
    data class Content(val monster: MonsterModel, val isFavorite: Boolean = false) : MonsterDetailUiState
    data class Error(val error: DataError) : MonsterDetailUiState
}

sealed interface MonsterDetailAction {
    data object ToggleFavorite : MonsterDetailAction
    data object Retry : MonsterDetailAction
}
