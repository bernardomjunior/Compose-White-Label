package com.bernardo.whitelabel.sample.dnd.favorites.presentation

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.usecase.GetMonsterUseCase
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.FakeMonsterRepository
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.PreviewMonsters
import com.bernardo.whitelabel.sample.dnd.common.FakeFavoriteRepository
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteModel
import com.bernardo.whitelabel.sample.dnd.common.domain.usecase.ObserveFavoritesUseCase
import com.bernardo.whitelabel.sample.dnd.common.domain.usecase.RemoveFavoriteUseCase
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
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val goblin = FavoriteModel(kind = FavoriteKind.Monster, index = "goblin", name = "Goblin")
    private val fireball = FavoriteModel(kind = FavoriteKind.Spell, index = "fireball", name = "Fireball", level = 3)

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(
        favorites: FakeFavoriteRepository = FakeFavoriteRepository(),
        monsters: FakeMonsterRepository = FakeMonsterRepository(),
    ) = FavoritesViewModel(
        observeFavorites = ObserveFavoritesUseCase(favorites),
        removeFavorite = RemoveFavoriteUseCase(favorites),
        getMonster = GetMonsterUseCase(monsters),
    )

    @Test
    fun startsLoadingThenShowsTheEmptyState() = runTest(dispatcher) {
        val viewModel = viewModel()

        assertEquals(expected = FavoritesUiState.Loading, actual = viewModel.state.value)
        advanceUntilIdle()

        assertEquals(expected = FavoritesUiState.Empty, actual = viewModel.state.value)
    }

    @Test
    fun groupsFavoritesByKind() = runTest(dispatcher) {
        val viewModel = viewModel(favorites = FakeFavoriteRepository(listOf(fireball, goblin)))
        advanceUntilIdle()

        assertEquals(
            expected = FavoritesUiState.Content(monsters = listOf(goblin), spells = listOf(fireball)),
            actual = viewModel.state.value,
        )
    }

    @Test
    fun removingTheLastFavoriteShowsTheEmptyState() = runTest(dispatcher) {
        val favorites = FakeFavoriteRepository(listOf(goblin))
        val viewModel = viewModel(favorites = favorites)
        advanceUntilIdle()

        viewModel.onAction(FavoritesAction.Remove(goblin))
        advanceUntilIdle()

        assertEquals(expected = emptyList(), actual = favorites.current)
        assertEquals(expected = FavoritesUiState.Empty, actual = viewModel.state.value)
    }

    @Test
    fun aShownMonsterGetsItsPictureOnce() = runTest(dispatcher) {
        val monsters = FakeMonsterRepository(
            detailResults = listOf(
                DataResult.Success(PreviewMonsters.goblin.copy(imageUrl = "https://example.test/goblin.png")),
            ),
        )
        val viewModel = viewModel(favorites = FakeFavoriteRepository(listOf(goblin)), monsters = monsters)
        advanceUntilIdle()

        viewModel.onAction(FavoritesAction.MonsterShown("goblin"))
        viewModel.onAction(FavoritesAction.MonsterShown("goblin"))
        advanceUntilIdle()

        val content = assertIs<FavoritesUiState.Content>(viewModel.state.value)
        assertEquals(expected = mapOf("goblin" to "https://example.test/goblin.png"), actual = content.monsterImages)
        assertEquals(expected = listOf("goblin"), actual = monsters.detailCalls)
    }

    @Test
    fun aFailedPictureLookupIsTriedAgain() = runTest(dispatcher) {
        val monsters = FakeMonsterRepository(detailResults = listOf(DataResult.Failure(DataError.Network)))
        val viewModel = viewModel(favorites = FakeFavoriteRepository(listOf(goblin)), monsters = monsters)
        advanceUntilIdle()

        viewModel.onAction(FavoritesAction.MonsterShown("goblin"))
        advanceUntilIdle()
        viewModel.onAction(FavoritesAction.MonsterShown("goblin"))
        advanceUntilIdle()

        assertEquals(expected = listOf("goblin", "goblin"), actual = monsters.detailCalls)
    }

    @Test
    fun keysRoundTrip() {
        assertEquals(expected = "Monster/goblin", actual = goblin.key())
        assertEquals(expected = FavoriteKind.Spell to "fireball", actual = parseFavoriteKey(fireball.key()))
        assertEquals(expected = null, actual = parseFavoriteKey("Dragon/goblin"))
    }
}
