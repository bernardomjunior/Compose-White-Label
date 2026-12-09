package com.bernardo.whitelabel.sample.dnd.common.domain.usecase

import com.bernardo.whitelabel.core.common.usecase.UseCase
import com.bernardo.whitelabel.sample.dnd.common.domain.SettingsRepository
import com.bernardo.whitelabel.sample.dnd.common.domain.ThemeMode

/** Persists the user's chosen color mode. */
class SetThemeModeUseCase(private val repository: SettingsRepository) : UseCase<ThemeMode, Unit> {
    override suspend fun invoke(params: ThemeMode) = repository.setThemeMode(params)
}
