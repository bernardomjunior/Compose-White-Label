package com.bernardo.whitelabel.sample.handbook

import com.bernardo.whitelabel.sample.handbook.common.FakeSettingsRepository
import com.bernardo.whitelabel.sample.handbook.common.data.cache.OfflineTracker
import com.bernardo.whitelabel.sample.handbook.common.domain.ThemeMode
import com.bernardo.whitelabel.sample.handbook.common.domain.usecase.ObserveOfflineStatusUseCase
import com.bernardo.whitelabel.sample.handbook.common.domain.usecase.ObserveThemeModeUseCase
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
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(
        settings: FakeSettingsRepository = FakeSettingsRepository(),
        offline: OfflineTracker = OfflineTracker(),
    ) = AppViewModel(
        observeThemeMode = ObserveThemeModeUseCase(settings),
        observeOfflineStatus = ObserveOfflineStatusUseCase(offline),
    )

    @Test
    fun followsTheStoredThemeMode() = runTest(dispatcher) {
        val settings = FakeSettingsRepository(ThemeMode.Dark)
        val viewModel = viewModel(settings = settings)
        advanceUntilIdle()

        assertEquals(expected = ThemeMode.Dark, actual = viewModel.themeMode.value)

        settings.setThemeMode(ThemeMode.Light)
        advanceUntilIdle()

        assertEquals(expected = ThemeMode.Light, actual = viewModel.themeMode.value)
    }

    @Test
    fun reflectsOfflineTrackerUpdates() = runTest(dispatcher) {
        val offline = OfflineTracker()
        val viewModel = viewModel(offline = offline)

        assertFalse(viewModel.isOffline.value)

        offline.report(true)
        assertTrue(viewModel.isOffline.value)

        offline.report(false)
        assertFalse(viewModel.isOffline.value)
    }
}
