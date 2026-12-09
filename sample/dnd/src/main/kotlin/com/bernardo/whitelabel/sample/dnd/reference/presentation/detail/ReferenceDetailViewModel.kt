package com.bernardo.whitelabel.sample.dnd.reference.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceKind
import com.bernardo.whitelabel.sample.dnd.reference.domain.usecase.GetReferenceDocumentUseCase
import com.bernardo.whitelabel.sample.dnd.reference.presentation.ReferenceDetailAction
import com.bernardo.whitelabel.sample.dnd.reference.presentation.ReferenceDetailUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** One reference entry, identified by its [kind] and API [index]. */
class ReferenceDetailViewModel(
    private val kind: ReferenceKind,
    private val index: String,
    private val getReferenceDocument: GetReferenceDocumentUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<ReferenceDetailUiState>(ReferenceDetailUiState.Loading)
    val state: StateFlow<ReferenceDetailUiState> = _state.asStateFlow()

    private var loading: Job? = null

    init {
        load()
    }

    fun onAction(action: ReferenceDetailAction) {
        when (action) {
            ReferenceDetailAction.Retry -> load()
        }
    }

    private fun load() {
        loading?.cancel()
        loading = viewModelScope.launch {
            _state.value = ReferenceDetailUiState.Loading
            val result = getReferenceDocument(GetReferenceDocumentUseCase.Params(kind = kind, index = index))
            _state.value = when (result) {
                is DataResult.Success -> ReferenceDetailUiState.Content(result.value)
                is DataResult.Failure -> ReferenceDetailUiState.Error(result.error)
            }
        }
    }
}
