package com.bernardo.whitelabel.sample.handbook

import com.bernardo.whitelabel.sample.handbook.common.data.repository.SettingsRepositoryImpl
import com.bernardo.whitelabel.sample.handbook.common.data.storage.platformStorageModule
import com.bernardo.whitelabel.sample.handbook.common.domain.SettingsRepository
import com.bernardo.whitelabel.sample.handbook.common.domain.usecase.ObserveThemeModeUseCase
import com.bernardo.whitelabel.sample.handbook.common.domain.usecase.SetThemeModeUseCase
import com.bernardo.whitelabel.sample.handbook.settings.settingsModule
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * Koin bindings of Android Handbook. Loaded by `initKoin`; includes platform storage and each
 * feature's module.
 */
fun handbookModule(): Module = module {
    includes(platformStorageModule)
    single<SettingsRepository> { SettingsRepositoryImpl(get()) }
    factoryOf(::ObserveThemeModeUseCase)
    factoryOf(::SetThemeModeUseCase)
    viewModelOf(::AppViewModel)
    includes(settingsModule)
}
