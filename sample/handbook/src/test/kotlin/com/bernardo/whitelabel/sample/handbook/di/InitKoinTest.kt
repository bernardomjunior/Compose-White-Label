package com.bernardo.whitelabel.sample.handbook.di

import com.bernardo.whitelabel.core.brand.BrandConfig
import com.bernardo.whitelabel.core.network.NetworkClient
import com.bernardo.whitelabel.sample.handbook.common.FakeSettingsRepository
import com.bernardo.whitelabel.sample.handbook.common.domain.SettingsRepository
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
    fun resolvesCoreAndBrandBindings() {
        val koin = initKoin(
            extraModules = listOf(
                module {
                    single<SettingsRepository> { FakeSettingsRepository() }
                },
            ),
        ).koin

        val brand = koin.get<BrandConfig>()
        val handbookBrand = koin.get<HandbookBrandConfig>()

        assertNotNull(koin.get<NetworkClient>())
        assertNotNull(koin.get<ObserveThemeModeUseCase>())
        assertNotNull(koin.get<SetThemeModeUseCase>())
        assertEquals(expected = handbookBrand.appName, actual = brand.appName)
    }
}
