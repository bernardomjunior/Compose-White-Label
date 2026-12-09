package com.bernardo.whitelabel.sample.dnd.spellbook.presentation.detail

import app.cash.turbine.test
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.common.FakeFavoriteRepository
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteModel
import com.bernardo.whitelabel.sample.dnd.common.domain.usecase.ObserveFavoriteIndexesUseCase
import com.bernardo.whitelabel.sample.dnd.common.domain.usecase.ToggleFavoriteUseCase
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.usecase.GetSpellUseCase
import com.bernardo.whitelabel.sample.dnd.spellbook.presentation.FakeSpellRepository
import com.bernardo.whitelabel.sample.dnd.spellbook.presentation.PreviewSpells
import com.bernardo.whitelabel.sample.dnd.spellbook.presentation.SpellDetailAction
import com.bernardo.whitelabel.sample.dnd.spellbook.presentation.SpellDetailUiState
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
class SpellDetailViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(
        index: String = "fireball",
        repository: FakeSpellRepository = FakeSpellRepository(),
        favorites: FakeFavoriteRepository = FakeFavoriteRepository(),
    ) = SpellDetailViewModel(
        index = index,
        getSpell = GetSpellUseCase(repository),
        observeFavoriteIndexes = ObserveFavoriteIndexesUseCase(favorites),
        toggleFavorite = ToggleFavoriteUseCase(favorites),
    )

    @Test
    fun loadsTheSpellForItsIndex() = runTest(dispatcher) {
        val repository = FakeSpellRepository()
        val viewModel = viewModel(repository = repository)

        viewModel.state.test {
            assertEquals(expected = SpellDetailUiState.Loading, actual = awaitItem())
            assertEquals(expected = SpellDetailUiState.Content(PreviewSpells.fireball), actual = awaitItem())
        }
        assertEquals(expected = listOf("fireball"), actual = repository.detailCalls)
    }

    @Test
    fun errorThenRetryShowsTheSpell() = runTest(dispatcher) {
        val repository = FakeSpellRepository(
            detailResults = listOf(DataResult.Failure(DataError.NotFound), DataResult.Success(PreviewSpells.fireball)),
        )
        val viewModel = viewModel(repository = repository)

        viewModel.state.test {
            assertEquals(expected = SpellDetailUiState.Loading, actual = awaitItem())
            assertEquals(expected = SpellDetailUiState.Error(DataError.NotFound), actual = awaitItem())

            viewModel.onAction(SpellDetailAction.Retry)

            assertEquals(expected = SpellDetailUiState.Loading, actual = awaitItem())
            assertEquals(expected = SpellDetailUiState.Content(PreviewSpells.fireball), actual = awaitItem())
        }
    }

    @Test
    fun aSavedSpellIsShownAsFavorite() = runTest(dispatcher) {
        val favorites = FakeFavoriteRepository(
            listOf(FavoriteModel(kind = FavoriteKind.Spell, index = "fireball", name = "Fireball", level = 3)),
        )
        val viewModel = viewModel(favorites = favorites)
        advanceUntilIdle()

        assertEquals(
            expected = SpellDetailUiState.Content(spell = PreviewSpells.fireball, isFavorite = true),
            actual = viewModel.state.value,
        )
    }

    @Test
    fun togglingSavesTheSpellWithItsLevel() = runTest(dispatcher) {
        val favorites = FakeFavoriteRepository()
        val viewModel = viewModel(favorites = favorites)
        advanceUntilIdle()

        viewModel.onAction(SpellDetailAction.ToggleFavorite)
        advanceUntilIdle()

        assertEquals(
            expected = listOf(
                FavoriteModel(kind = FavoriteKind.Spell, index = "fireball", name = "Fireball", level = 3),
            ),
            actual = favorites.current,
        )
    }
}
