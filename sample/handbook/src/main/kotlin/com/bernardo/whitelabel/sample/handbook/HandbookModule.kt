package com.bernardo.whitelabel.sample.handbook

import com.bernardo.whitelabel.core.brand.BrandConfig
import com.bernardo.whitelabel.sample.handbook.catalog.catalogModule
import com.bernardo.whitelabel.sample.handbook.catalog.data.BundledCurriculumSource
import com.bernardo.whitelabel.sample.handbook.catalog.data.ResourceBundledCurriculumSource
import com.bernardo.whitelabel.sample.handbook.common.data.cache.CachedResponseDao
import com.bernardo.whitelabel.sample.handbook.common.data.cache.OfflineTracker
import com.bernardo.whitelabel.sample.handbook.common.data.remote.LearningApi
import com.bernardo.whitelabel.sample.handbook.common.data.repository.SettingsRepositoryImpl
import com.bernardo.whitelabel.sample.handbook.common.data.storage.HandbookDatabase
import com.bernardo.whitelabel.sample.handbook.common.data.storage.platformStorageModule
import com.bernardo.whitelabel.sample.handbook.common.domain.OfflineStatus
import com.bernardo.whitelabel.sample.handbook.common.domain.SettingsRepository
import com.bernardo.whitelabel.sample.handbook.common.domain.usecase.ObserveOfflineStatusUseCase
import com.bernardo.whitelabel.sample.handbook.common.domain.usecase.ObserveThemeModeUseCase
import com.bernardo.whitelabel.sample.handbook.common.domain.usecase.SetThemeModeUseCase
import com.bernardo.whitelabel.sample.handbook.generated.resources.Res
import com.bernardo.whitelabel.sample.handbook.settings.settingsModule
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import kotlin.time.Clock

/**
 * Koin bindings of Android Handbook. Loaded by `initKoin`; includes platform storage and each
 * feature's module.
 *
 * @param cache how API responses are cached (disabled in mock builds so mock fixtures are never
 * shadowed by cached or bundled data).
 */
fun handbookModule(cache: HandbookCacheConfig = HandbookCacheConfig()): Module = module {
    includes(platformStorageModule)
    single<CachedResponseDao> { get<HandbookDatabase>().cachedResponseDao() }
    single { OfflineTracker() }
    single<OfflineStatus> { get<OfflineTracker>() }
    single {
        LearningApi(
            client = get(),
            cache = get(),
            offline = get(),
            baseUrl = get<BrandConfig>().apiBaseUrl,
            config = cache,
            now = { Clock.System.now().toEpochMilliseconds() },
        )
    }
    single<BundledCurriculumSource> {
        if (cache.enabled) {
            ResourceBundledCurriculumSource(Res::readBytes)
        } else {
            BundledCurriculumSource { null }
        }
    }
    single<SettingsRepository> { SettingsRepositoryImpl(get()) }
    factoryOf(::ObserveThemeModeUseCase)
    factoryOf(::SetThemeModeUseCase)
    factoryOf(::ObserveOfflineStatusUseCase)
    viewModelOf(::AppViewModel)
    includes(catalogModule, settingsModule)
}
