package com.bernardo.whitelabel.sample.dnd.bestiary.presentation.detail

import app.cash.turbine.test
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.usecase.GetMonsterUseCase
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.FakeMonsterRepository
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.PreviewMonsters
import com.bernardo.whitelabel.sample.dnd.common.FakeFavoriteRepository
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteModel
import com.bernardo.whitelabel.sample.dnd.common.domain.usecase.ObserveFavoriteIndexesUseCase
import com.bernardo.whitelabel.sample.dnd.common.domain.usecase.ToggleFavoriteUseCase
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
class MonsterDetailViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(
        index: String = "goblin",
        repository: FakeMonsterRepository = FakeMonsterRepository(),
        favorites: FakeFavoriteRepository = FakeFavoriteRepository(),
    ) = MonsterDetailViewModel(
        index = index,
        getMonster = GetMonsterUseCase(repository),
        observeFavoriteIndexes = ObserveFavoriteIndexesUseCase(favorites),
        toggleFavorite = ToggleFavoriteUseCase(favorites),
    )

    @Test
    fun loadsTheMonsterForItsIndex() = runTest(dispatcher) {
        val repository = FakeMonsterRepository()
        val viewModel = viewModel(repository = repository)

        viewModel.state.test {
            assertEquals(expected = MonsterDetailUiState.Loading, actual = awaitItem())
            assertEquals(expected = MonsterDetailUiState.Content(PreviewMonsters.goblin), actual = awaitItem())
        }
        assertEquals(expected = listOf("goblin"), actual = repository.detailCalls)
    }

    @Test
    fun errorThenRetryShowsTheMonster() = runTest(dispatcher) {
        val repository = FakeMonsterRepository(
            detailResults = listOf(DataResult.Failure(DataError.NotFound), DataResult.Success(PreviewMonsters.goblin)),
        )
        val viewModel = viewModel(repository = repository)

        viewModel.state.test {
            assertEquals(expected = MonsterDetailUiState.Loading, actual = awaitItem())
            assertEquals(expected = MonsterDetailUiState.Error(DataError.NotFound), actual = awaitItem())

            viewModel.onAction(MonsterDetailAction.Retry)

            assertEquals(expected = MonsterDetailUiState.Loading, actual = awaitItem())
            assertEquals(expected = MonsterDetailUiState.Content(PreviewMonsters.goblin), actual = awaitItem())
        }
    }

    @Test
    fun aSavedMonsterIsShownAsFavorite() = runTest(dispatcher) {
        val favorites = FakeFavoriteRepository(
            listOf(FavoriteModel(kind = FavoriteKind.Monster, index = "goblin", name = "Goblin")),
        )
        val viewModel = viewModel(favorites = favorites)
        advanceUntilIdle()

        assertEquals(
            expected = MonsterDetailUiState.Content(monster = PreviewMonsters.goblin, isFavorite = true),
            actual = viewModel.state.value,
        )
    }

    @Test
    fun togglingSavesAndRemovesTheMonster() = runTest(dispatcher) {
        val favorites = FakeFavoriteRepository()
        val viewModel = viewModel(favorites = favorites)
        advanceUntilIdle()

        viewModel.onAction(MonsterDetailAction.ToggleFavorite)
        advanceUntilIdle()

        assertEquals(
            expected = listOf(FavoriteModel(kind = FavoriteKind.Monster, index = "goblin", name = "Goblin")),
            actual = favorites.current,
        )
        assertEquals(
            expected = MonsterDetailUiState.Content(monster = PreviewMonsters.goblin, isFavorite = true),
            actual = viewModel.state.value,
        )

        viewModel.onAction(MonsterDetailAction.ToggleFavorite)
        advanceUntilIdle()

        assertEquals(expected = emptyList(), actual = favorites.current)
        assertEquals(
            expected = MonsterDetailUiState.Content(monster = PreviewMonsters.goblin, isFavorite = false),
            actual = viewModel.state.value,
        )
    }

    @Test
    fun togglingBeforeTheMonsterLoadsDoesNothing() = runTest(dispatcher) {
        val favorites = FakeFavoriteRepository()
        val viewModel = viewModel(favorites = favorites)

        viewModel.onAction(MonsterDetailAction.ToggleFavorite)
        advanceUntilIdle()

        assertEquals(expected = emptyList(), actual = favorites.current)
    }
}
