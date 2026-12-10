package com.bernardo.whitelabel.sample.handbook.catalog.presentation.detail

import com.bernardo.whitelabel.sample.handbook.catalog.domain.LessonModel
import com.bernardo.whitelabel.sample.handbook.common.domain.DataError

/** UI state of the lesson reader screen. */
sealed interface LessonDetailUiState {
    data object Loading : LessonDetailUiState
    data class Content(val lesson: LessonModel) : LessonDetailUiState
    data class Error(val error: DataError) : LessonDetailUiState
}

/** User actions handled by [LessonDetailViewModel]. */
sealed interface LessonDetailAction {
    data object Retry : LessonDetailAction
}
