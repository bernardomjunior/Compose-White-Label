package com.bernardo.whitelabel.sample.handbook.settings.presentation

import com.bernardo.whitelabel.sample.handbook.common.domain.ThemeMode

/** What the settings screen shows. */
data class SettingsUiState(val appName: String = "", val themeMode: ThemeMode = ThemeMode.System)

/** User actions on the settings screen. */
sealed interface SettingsAction {
    data class ThemeModeSelected(val mode: ThemeMode) : SettingsAction
}
