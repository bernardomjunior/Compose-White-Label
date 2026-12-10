package com.bernardo.whitelabel.sample.handbook.settings.presentation

import com.bernardo.whitelabel.sample.handbook.common.FakeSettingsRepository
import com.bernardo.whitelabel.sample.handbook.common.domain.ThemeMode
import com.bernardo.whitelabel.sample.handbook.common.domain.usecase.ObserveThemeModeUseCase
import com.bernardo.whitelabel.sample.handbook.common.domain.usecase.SetThemeModeUseCase
import com.bernardo.whitelabel.sample.handbook.theme.HandbookBrand
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(settings: FakeSettingsRepository = FakeSettingsRepository()) = SettingsViewModel(
        brand = HandbookBrand,
        observeThemeMode = ObserveThemeModeUseCase(settings),
        setThemeMode = SetThemeModeUseCase(settings),
    )

    @Test
    fun showsBrandNameAndStoredThemeMode() = runTest(dispatcher) {
        val viewModel = viewModel(FakeSettingsRepository(ThemeMode.Dark))
        advanceUntilIdle()

        assertEquals(expected = HandbookBrand.appName, actual = viewModel.state.value.appName)
        assertEquals(expected = ThemeMode.Dark, actual = viewModel.state.value.themeMode)
    }

    @Test
    fun selectingAThemeModeStoresItAndUpdatesTheState() = runTest(dispatcher) {
        val settings = FakeSettingsRepository()
        val viewModel = viewModel(settings)
        advanceUntilIdle()

        viewModel.onAction(SettingsAction.ThemeModeSelected(ThemeMode.Light))
        advanceUntilIdle()

        assertEquals(expected = ThemeMode.Light, actual = settings.current)
        assertEquals(expected = ThemeMode.Light, actual = viewModel.state.value.themeMode)
    }
}
