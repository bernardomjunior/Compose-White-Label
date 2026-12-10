package com.bernardo.whitelabel.sample.handbook.di

import com.bernardo.whitelabel.core.brand.BrandConfig
import com.bernardo.whitelabel.core.network.NetworkClient
import com.bernardo.whitelabel.sample.handbook.catalog.domain.CurriculumRepository
import com.bernardo.whitelabel.sample.handbook.catalog.domain.usecase.GetCatalogUseCase
import com.bernardo.whitelabel.sample.handbook.catalog.domain.usecase.GetLessonUseCase
import com.bernardo.whitelabel.sample.handbook.common.FakeCachedResponseDao
import com.bernardo.whitelabel.sample.handbook.common.FakeSettingsRepository
import com.bernardo.whitelabel.sample.handbook.common.data.cache.CachedResponseDao
import com.bernardo.whitelabel.sample.handbook.common.domain.SettingsRepository
import com.bernardo.whitelabel.sample.handbook.common.domain.usecase.ObserveOfflineStatusUseCase
import com.bernardo.whitelabel.sample.handbook.common.domain.usecase.ObserveThemeModeUseCase
import com.bernardo.whitelabel.sample.handbook.common.domain.usecase.SetThemeModeUseCase
import com.bernardo.whitelabel.sample.handbook.theme.HandbookBrandConfig
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class InitKoinTest {

    @AfterTest
    fun tearDown() = stopKoin()

    @Test
    fun resolvesCoreBrandAndCatalogBindings() {
        val koin = initKoin(
            extraModules = listOf(
                module {
                    single<SettingsRepository> { FakeSettingsRepository() }
                    single<CachedResponseDao> { FakeCachedResponseDao() }
                },
            ),
        ).koin

        val brand = koin.get<BrandConfig>()
        val handbookBrand = koin.get<HandbookBrandConfig>()

        assertNotNull(koin.get<NetworkClient>())
        assertNotNull(koin.get<ObserveThemeModeUseCase>())
        assertNotNull(koin.get<SetThemeModeUseCase>())
        assertNotNull(koin.get<ObserveOfflineStatusUseCase>())
        assertNotNull(koin.get<CurriculumRepository>())
        assertNotNull(koin.get<GetCatalogUseCase>())
        assertNotNull(koin.get<GetLessonUseCase>())
        assertEquals(expected = handbookBrand.appName, actual = brand.appName)
    }
}
