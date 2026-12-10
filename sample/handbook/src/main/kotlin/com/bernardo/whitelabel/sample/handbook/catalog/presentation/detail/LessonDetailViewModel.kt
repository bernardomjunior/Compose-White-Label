package com.bernardo.whitelabel.sample.handbook.catalog.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.handbook.catalog.domain.usecase.GetLessonUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Loads one lesson's structured sections and handles retries. */
class LessonDetailViewModel(private val lessonId: String, private val getLesson: GetLessonUseCase) : ViewModel() {

    private val _state = MutableStateFlow<LessonDetailUiState>(LessonDetailUiState.Loading)
    val state: StateFlow<LessonDetailUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        load()
    }

    fun onAction(action: LessonDetailAction) {
        when (action) {
            LessonDetailAction.Retry -> load()
        }
    }

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.value = LessonDetailUiState.Loading
            _state.value = when (val result = getLesson(lessonId)) {
                is DataResult.Success -> LessonDetailUiState.Content(result.value)
                is DataResult.Failure -> LessonDetailUiState.Error(result.error)
            }
        }
    }
}
