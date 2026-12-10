package com.bernardo.whitelabel.sample.handbook.settings

import com.bernardo.whitelabel.sample.handbook.settings.presentation.SettingsViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Koin bindings of the settings feature. */
internal val settingsModule = module {
    viewModelOf(::SettingsViewModel)
}
