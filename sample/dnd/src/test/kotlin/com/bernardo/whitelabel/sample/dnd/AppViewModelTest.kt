package com.bernardo.whitelabel.sample.dnd

import com.bernardo.whitelabel.sample.dnd.common.FakeSettingsRepository
import com.bernardo.whitelabel.sample.dnd.common.data.cache.OfflineTracker
import com.bernardo.whitelabel.sample.dnd.common.domain.ThemeMode
import com.bernardo.whitelabel.sample.dnd.common.domain.usecase.ObserveOfflineStatusUseCase
import com.bernardo.whitelabel.sample.dnd.common.domain.usecase.ObserveThemeModeUseCase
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
class AppViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(
        settings: FakeSettingsRepository = FakeSettingsRepository(),
        offlineStatus: OfflineTracker = OfflineTracker(),
    ) = AppViewModel(
        observeThemeMode = ObserveThemeModeUseCase(settings),
        observeOfflineStatus = ObserveOfflineStatusUseCase(offlineStatus),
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
    fun followsTheOfflineStatus() = runTest(dispatcher) {
        val tracker = OfflineTracker()
        val viewModel = viewModel(offlineStatus = tracker)

        assertEquals(expected = false, actual = viewModel.isOffline.value)

        tracker.report(true)
        assertEquals(expected = true, actual = viewModel.isOffline.value)

        tracker.report(false)
        assertEquals(expected = false, actual = viewModel.isOffline.value)
    }
}
