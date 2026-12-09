package com.bernardo.whitelabel.sample.dnd

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernardo.whitelabel.core.common.usecase.invoke
import com.bernardo.whitelabel.sample.dnd.common.domain.ThemeMode
import com.bernardo.whitelabel.sample.dnd.common.domain.usecase.ObserveOfflineStatusUseCase
import com.bernardo.whitelabel.sample.dnd.common.domain.usecase.ObserveThemeModeUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/** App-wide state that sits above every destination: the color mode and the offline banner. */
class AppViewModel(observeThemeMode: ObserveThemeModeUseCase, observeOfflineStatus: ObserveOfflineStatusUseCase) :
    ViewModel() {

    val themeMode: StateFlow<ThemeMode> =
        observeThemeMode().stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = ThemeMode.System,
        )

    /** True while the API cannot be reached (saved data is shown where there is any). */
    val isOffline: StateFlow<Boolean> = observeOfflineStatus()
}
