package com.bernardo.whitelabel.sample.handbook.catalog.presentation.list

import app.cash.turbine.test
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.handbook.catalog.domain.DifficultyLevel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.usecase.GetCatalogUseCase
import com.bernardo.whitelabel.sample.handbook.common.FakeCurriculumRepository
import com.bernardo.whitelabel.sample.handbook.common.SampleCurriculum
import com.bernardo.whitelabel.sample.handbook.common.domain.DataError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(repository: FakeCurriculumRepository = FakeCurriculumRepository()) =
        CatalogViewModel(getCatalog = GetCatalogUseCase(repository))

    @Test
    fun loadsTracksAndLessonsOnStart() = runTest(dispatcher) {
        val viewModel = viewModel()

        viewModel.state.test {
            assertEquals(expected = CatalogListState.Loading, actual = awaitItem().list)
            advanceUntilIdle()
            val loaded = awaitItem()
            assertEquals(expected = SampleCurriculum.tracks, actual = loaded.tracks)
            val content = assertIs<CatalogListState.Content>(loaded.list)
            assertEquals(expected = 3, actual = content.lessons.size)
        }
    }

    @Test
    fun debouncesSearchAndShowsEmptyWhenNothingMatches() = runTest(dispatcher) {
        val repository = FakeCurriculumRepository()
        val viewModel = viewModel(repository = repository)
        advanceUntilIdle()
        val initialCalls = repository.lessonsCalls

        viewModel.onAction(CatalogAction.QueryChanged("no-such-topic"))
        advanceTimeBy((SEARCH_DEBOUNCE_MILLIS - 1).milliseconds)
        assertEquals(expected = initialCalls, actual = repository.lessonsCalls)

        advanceTimeBy(1.milliseconds)
        advanceUntilIdle()
        assertEquals(expected = CatalogListState.Empty, actual = viewModel.state.value.list)

        // Clearing search applies without waiting for debounce.
        viewModel.onAction(CatalogAction.QueryChanged(""))
        advanceUntilIdle()
        val restored = assertIs<CatalogListState.Content>(viewModel.state.value.list)
        assertEquals(expected = 3, actual = restored.lessons.size)
    }

    @Test
    fun filtersByTrackAndDifficulty() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onAction(CatalogAction.TrackSelected("jetpack-compose"))
        advanceUntilIdle()
        val composeOnly = assertIs<CatalogListState.Content>(viewModel.state.value.list)
        assertEquals(expected = 2, actual = composeOnly.lessons.size)

        viewModel.onAction(CatalogAction.DifficultySelected(DifficultyLevel.ADVANCED))
        advanceUntilIdle()
        val advancedOnly = assertIs<CatalogListState.Content>(viewModel.state.value.list)
        assertEquals(expected = listOf("compose-side-effects"), actual = advancedOnly.lessons.map { it.id })
    }

    @Test
    fun retryRecoversFromNetworkError() = runTest(dispatcher) {
        val repository = FakeCurriculumRepository(lessonsResult = DataResult.Failure(DataError.Network))
        val viewModel = viewModel(repository = repository)
        advanceUntilIdle()

        val error = assertIs<CatalogListState.Error>(viewModel.state.value.list)
        assertEquals(expected = DataError.Network, actual = error.error)

        repository.lessonsResult = DataResult.Success(SampleCurriculum.lessons)
        viewModel.onAction(CatalogAction.Retry)
        advanceUntilIdle()

        val recovered = assertIs<CatalogListState.Content>(viewModel.state.value.list)
        assertEquals(expected = 3, actual = recovered.lessons.size)
    }
}
