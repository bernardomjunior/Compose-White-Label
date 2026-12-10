package com.bernardo.whitelabel.sample.handbook.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernardo.whitelabel.core.brand.BrandConfig
import com.bernardo.whitelabel.core.common.usecase.invoke
import com.bernardo.whitelabel.sample.handbook.common.domain.usecase.ObserveThemeModeUseCase
import com.bernardo.whitelabel.sample.handbook.common.domain.usecase.SetThemeModeUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Reads and changes the user's settings. */
class SettingsViewModel(
    brand: BrandConfig,
    private val observeThemeMode: ObserveThemeModeUseCase,
    private val setThemeMode: SetThemeModeUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState(appName = brand.appName))
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            observeThemeMode().collect { mode -> _state.update { it.copy(themeMode = mode) } }
        }
    }

    fun onAction(action: SettingsAction) {
        when (action) {
            is SettingsAction.ThemeModeSelected -> viewModelScope.launch { setThemeMode(action.mode) }
        }
    }
}
