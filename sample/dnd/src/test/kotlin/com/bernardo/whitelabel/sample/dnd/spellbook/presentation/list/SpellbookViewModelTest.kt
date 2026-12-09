package com.bernardo.whitelabel.sample.dnd.spellbook.presentation.list

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.common.FakeFavoriteRepository
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteModel
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellSchool
import com.bernardo.whitelabel.sample.dnd.spellbook.presentation.FakeSpellRepository
import com.bernardo.whitelabel.sample.dnd.spellbook.presentation.PreviewSpells
import com.bernardo.whitelabel.sample.dnd.spellbook.presentation.SpellListState
import com.bernardo.whitelabel.sample.dnd.spellbook.presentation.SpellQuery
import com.bernardo.whitelabel.sample.dnd.spellbook.presentation.SpellbookAction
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

@OptIn(ExperimentalCoroutinesApi::class)
class SpellbookViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun loadsEverySpellOnStart() = runTest(dispatcher) {
        val repository = FakeSpellRepository()
        val viewModel = SpellbookViewModel(repository = repository, favorites = FakeFavoriteRepository())

        assertEquals(expected = SpellListState.Loading, actual = viewModel.state.value.list)
        advanceUntilIdle()

        assertEquals(expected = SpellListState.Content(PreviewSpells.summaries), actual = viewModel.state.value.list)
        assertEquals(
            expected = listOf(SpellQuery(query = "", level = null, school = null)),
            actual = repository.listCalls,
        )
    }

    @Test
    fun typingIsDebouncedIntoOneSearch() = runTest(dispatcher) {
        val repository = FakeSpellRepository()
        val viewModel = SpellbookViewModel(repository = repository, favorites = FakeFavoriteRepository())
        advanceUntilIdle()

        viewModel.onAction(SpellbookAction.QueryChanged("f"))
        advanceTimeBy(100)
        viewModel.onAction(SpellbookAction.QueryChanged("fir"))
        assertEquals(expected = "fir", actual = viewModel.state.value.query)
        advanceUntilIdle()

        assertEquals(
            expected = listOf(
                SpellQuery(query = "", level = null, school = null),
                SpellQuery(query = "fir", level = null, school = null),
            ),
            actual = repository.listCalls,
        )
    }

    @Test
    fun levelZeroAndSchoolAreSentAndShown() = runTest(dispatcher) {
        val repository = FakeSpellRepository()
        val viewModel = SpellbookViewModel(repository = repository, favorites = FakeFavoriteRepository())
        advanceUntilIdle()

        viewModel.onAction(SpellbookAction.LevelSelected(0))
        advanceUntilIdle()
        viewModel.onAction(SpellbookAction.SchoolSelected(SpellSchool.Evocation))
        advanceUntilIdle()

        assertEquals(expected = 0, actual = viewModel.state.value.level)
        assertEquals(expected = SpellSchool.Evocation, actual = viewModel.state.value.school)
        assertEquals(
            expected = SpellQuery(query = "", level = 0, school = SpellSchool.Evocation),
            actual = repository.listCalls.last(),
        )
    }

    @Test
    fun noResultsShowTheEmptyState() = runTest(dispatcher) {
        val viewModel = SpellbookViewModel(
            repository = FakeSpellRepository(listResults = listOf(DataResult.Success(emptyList()))),
            favorites = FakeFavoriteRepository(),
        )
        advanceUntilIdle()

        assertEquals(expected = SpellListState.Empty, actual = viewModel.state.value.list)
    }

    @Test
    fun errorThenRetryLoadsAgain() = runTest(dispatcher) {
        val repository = FakeSpellRepository(
            listResults = listOf(DataResult.Failure(DataError.Network), DataResult.Success(PreviewSpells.summaries)),
        )
        val viewModel = SpellbookViewModel(repository = repository, favorites = FakeFavoriteRepository())
        advanceUntilIdle()
        assertEquals(expected = SpellListState.Error(DataError.Network), actual = viewModel.state.value.list)

        viewModel.onAction(SpellbookAction.Retry)
        advanceUntilIdle()

        assertEquals(expected = SpellListState.Content(PreviewSpells.summaries), actual = viewModel.state.value.list)
        assertEquals(expected = 2, actual = repository.listCalls.size)
    }

    @Test
    fun togglingASpellSavesItWithItsLevelAndRemovesItAgain() = runTest(dispatcher) {
        val favorites = FakeFavoriteRepository()
        val viewModel = SpellbookViewModel(repository = FakeSpellRepository(), favorites = favorites)
        advanceUntilIdle()
        val fireball = PreviewSpells.summaries.first { it.index == "fireball" }

        viewModel.onAction(SpellbookAction.ToggleFavorite(fireball))
        advanceUntilIdle()

        assertEquals(expected = setOf("fireball"), actual = viewModel.state.value.favorites)
        assertEquals(
            expected = listOf(
                FavoriteModel(kind = FavoriteKind.Spell, index = "fireball", name = "Fireball", level = 3),
            ),
            actual = favorites.current,
        )

        viewModel.onAction(SpellbookAction.ToggleFavorite(fireball))
        advanceUntilIdle()

        assertEquals(expected = emptySet(), actual = viewModel.state.value.favorites)
    }

    @Test
    fun onlySpellFavoritesAreShownAsFavorites() = runTest(dispatcher) {
        val favorites = FakeFavoriteRepository(
            listOf(
                FavoriteModel(kind = FavoriteKind.Monster, index = "lion", name = "Lion"),
                FavoriteModel(kind = FavoriteKind.Spell, index = "fireball", name = "Fireball", level = 3),
            ),
        )
        val viewModel = SpellbookViewModel(repository = FakeSpellRepository(), favorites = favorites)
        advanceUntilIdle()

        assertEquals(expected = setOf("fireball"), actual = viewModel.state.value.favorites)
    }
}
