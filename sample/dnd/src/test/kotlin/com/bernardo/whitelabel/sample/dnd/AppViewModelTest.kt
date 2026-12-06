package com.bernardo.whitelabel.sample.dnd

import com.bernardo.whitelabel.sample.dnd.common.FakeSettingsRepository
import com.bernardo.whitelabel.sample.dnd.common.data.cache.OfflineTracker
import com.bernardo.whitelabel.sample.dnd.common.domain.ThemeMode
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

    @Test
    fun followsTheStoredThemeMode() = runTest(dispatcher) {
        val settings = FakeSettingsRepository(ThemeMode.Dark)
        val viewModel = AppViewModel(settings = settings, offlineStatus = OfflineTracker())
        advanceUntilIdle()

        assertEquals(expected = ThemeMode.Dark, actual = viewModel.themeMode.value)

        settings.setThemeMode(ThemeMode.Light)
        advanceUntilIdle()

        assertEquals(expected = ThemeMode.Light, actual = viewModel.themeMode.value)
    }

    @Test
    fun followsTheOfflineStatus() = runTest(dispatcher) {
        val tracker = OfflineTracker()
        val viewModel = AppViewModel(settings = FakeSettingsRepository(), offlineStatus = tracker)

        assertEquals(expected = false, actual = viewModel.isOffline.value)

        tracker.report(true)
        assertEquals(expected = true, actual = viewModel.isOffline.value)

        tracker.report(false)
        assertEquals(expected = false, actual = viewModel.isOffline.value)
    }
}
