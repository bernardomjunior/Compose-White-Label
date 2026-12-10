package com.bernardo.whitelabel.sample.handbook.common.domain.usecase

import com.bernardo.whitelabel.core.common.usecase.FlowUseCase
import com.bernardo.whitelabel.sample.handbook.common.domain.SettingsRepository
import com.bernardo.whitelabel.sample.handbook.common.domain.ThemeMode
import kotlinx.coroutines.flow.Flow

/** Observes the user's selected color mode. */
class ObserveThemeModeUseCase(private val repository: SettingsRepository) : FlowUseCase<Unit, ThemeMode> {
    override fun invoke(params: Unit): Flow<ThemeMode> = repository.themeMode
}
