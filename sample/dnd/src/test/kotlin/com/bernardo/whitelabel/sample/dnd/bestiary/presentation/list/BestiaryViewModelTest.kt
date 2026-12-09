package com.bernardo.whitelabel.sample.dnd.bestiary.presentation.list

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterBriefModel
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterModel
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterRepository
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterSummaryModel
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.usecase.GetMonsterUseCase
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.usecase.GetMonstersUseCase
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.FakeMonsterRepository
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.PreviewMonsters
import com.bernardo.whitelabel.sample.dnd.common.FakeFavoriteRepository
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteModel
import com.bernardo.whitelabel.sample.dnd.common.domain.usecase.ObserveFavoriteIndexesUseCase
import com.bernardo.whitelabel.sample.dnd.common.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.CompletableDeferred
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
class BestiaryViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(
        repository: MonsterRepository = FakeMonsterRepository(),
        favorites: FakeFavoriteRepository = FakeFavoriteRepository(),
    ) = BestiaryViewModel(
        getMonsters = GetMonstersUseCase(repository),
        getMonster = GetMonsterUseCase(repository),
        observeFavoriteIndexes = ObserveFavoriteIndexesUseCase(favorites),
        toggleFavorite = ToggleFavoriteUseCase(favorites),
    )

    @Test
    fun loadsEveryMonsterOnStart() = runTest(dispatcher) {
        val repository = FakeMonsterRepository()
        val viewModel = viewModel(repository = repository)

        assertEquals(expected = MonsterListState.Loading, actual = viewModel.state.value.list)
        advanceUntilIdle()

        assertEquals(
            expected = MonsterListState.Content(PreviewMonsters.summaries),
            actual = viewModel.state.value.list,
        )
        assertEquals(expected = listOf<Pair<String, Double?>>("" to null), actual = repository.listCalls)
    }

    @Test
    fun typingIsDebouncedIntoOneSearch() = runTest(dispatcher) {
        val repository = FakeMonsterRepository()
        val viewModel = viewModel(repository = repository)
        advanceUntilIdle()

        viewModel.onAction(BestiaryAction.QueryChanged("g"))
        advanceTimeBy(100)
        viewModel.onAction(BestiaryAction.QueryChanged("go"))
        advanceTimeBy(100)
        viewModel.onAction(BestiaryAction.QueryChanged("gob"))
        assertEquals(expected = "gob", actual = viewModel.state.value.query)
        advanceUntilIdle()

        assertEquals(
            expected = listOf<Pair<String, Double?>>("" to null, "gob" to null),
            actual = repository.listCalls,
        )
    }

    @Test
    fun challengeRatingIsSentAndShown() = runTest(dispatcher) {
        val repository = FakeMonsterRepository()
        val viewModel = viewModel(repository = repository)
        advanceUntilIdle()

        viewModel.onAction(BestiaryAction.ChallengeRatingSelected(0.25))
        advanceUntilIdle()

        assertEquals(expected = 0.25, actual = viewModel.state.value.challengeRating)
        assertEquals<Pair<String, Double?>>(expected = "" to 0.25, actual = repository.listCalls.last())
    }

    @Test
    fun onlyChallengeRatingsAsksForEachRatingAndMergesTheResults() = runTest(dispatcher) {
        val repository = FakeMonsterRepository()
        val viewModel = viewModel(repository = repository)
        advanceUntilIdle()

        viewModel.onAction(BestiaryAction.OnlyChallengeRatings(listOf(0.25, 0.5)))
        advanceUntilIdle()

        assertEquals(
            expected = listOf<Pair<String, Double?>>("" to null, "" to 0.25, "" to 0.5),
            actual = repository.listCalls,
        )
        // Both ratings returned the same monsters: each shows once, by name.
        assertEquals(
            expected = MonsterListState.Content(PreviewMonsters.summaries),
            actual = viewModel.state.value.list,
        )
    }

    @Test
    fun onlyNoChallengeRatingsShowsTheEmptyStateWithoutRequests() = runTest(dispatcher) {
        val repository = FakeMonsterRepository()
        val viewModel = viewModel(repository = repository)
        advanceUntilIdle()

        viewModel.onAction(BestiaryAction.OnlyChallengeRatings(emptyList()))
        advanceUntilIdle()

        assertEquals(expected = MonsterListState.Empty, actual = viewModel.state.value.list)
        assertEquals(expected = 1, actual = repository.listCalls.size)
    }

    @Test
    fun clearingTheRatingLimitLoadsTheFullListAgain() = runTest(dispatcher) {
        val repository = FakeMonsterRepository()
        val viewModel = viewModel(repository = repository)
        advanceUntilIdle()
        viewModel.onAction(BestiaryAction.OnlyChallengeRatings(listOf(1.0)))
        advanceUntilIdle()

        viewModel.onAction(BestiaryAction.OnlyChallengeRatings(null))
        advanceUntilIdle()

        assertEquals<Pair<String, Double?>>(expected = "" to null, actual = repository.listCalls.last())
    }

    @Test
    fun noResultsShowTheEmptyState() = runTest(dispatcher) {
        val viewModel = viewModel(
            repository = FakeMonsterRepository(listResults = listOf(DataResult.Success(emptyList()))),
        )
        advanceUntilIdle()

        assertEquals(expected = MonsterListState.Empty, actual = viewModel.state.value.list)
    }

    @Test
    fun errorThenRetryLoadsAgain() = runTest(dispatcher) {
        val repository = FakeMonsterRepository(
            listResults = listOf(DataResult.Failure(DataError.Network), DataResult.Success(PreviewMonsters.summaries)),
        )
        val viewModel = viewModel(repository = repository)
        advanceUntilIdle()
        assertEquals(expected = MonsterListState.Error(DataError.Network), actual = viewModel.state.value.list)

        viewModel.onAction(BestiaryAction.Retry)
        advanceUntilIdle()

        assertEquals(
            expected = MonsterListState.Content(PreviewMonsters.summaries),
            actual = viewModel.state.value.list,
        )
        assertEquals(expected = 2, actual = repository.listCalls.size)
    }

    @Test
    fun togglingAMonsterAddsAndRemovesItAsAFavorite() = runTest(dispatcher) {
        val favorites = FakeFavoriteRepository()
        val viewModel = viewModel(favorites = favorites)
        advanceUntilIdle()
        val goblin = PreviewMonsters.summaries.first()

        viewModel.onAction(BestiaryAction.ToggleFavorite(goblin))
        advanceUntilIdle()

        assertEquals(expected = setOf(goblin.index), actual = viewModel.state.value.favorites)
        assertEquals(
            expected = listOf(FavoriteModel(kind = FavoriteKind.Monster, index = goblin.index, name = goblin.name)),
            actual = favorites.current,
        )

        viewModel.onAction(BestiaryAction.ToggleFavorite(goblin))
        advanceUntilIdle()

        assertEquals(expected = emptySet(), actual = viewModel.state.value.favorites)
    }

    @Test
    fun onlyMonsterFavoritesAreShownAsFavorites() = runTest(dispatcher) {
        val favorites = FakeFavoriteRepository(
            listOf(
                FavoriteModel(kind = FavoriteKind.Spell, index = "fireball", name = "Fireball", level = 3),
                FavoriteModel(kind = FavoriteKind.Monster, index = "lion", name = "Lion"),
            ),
        )
        val viewModel = viewModel(favorites = favorites)
        advanceUntilIdle()

        assertEquals(expected = setOf("lion"), actual = viewModel.state.value.favorites)
    }

    @Test
    fun aRowShownLoadsItsBriefOnlyOnce() = runTest(dispatcher) {
        val repository = FakeMonsterRepository()
        val viewModel = viewModel(repository = repository)
        advanceUntilIdle()

        viewModel.onAction(BestiaryAction.RowShown("goblin"))
        viewModel.onAction(BestiaryAction.RowShown("goblin"))
        advanceUntilIdle()
        viewModel.onAction(BestiaryAction.RowShown("goblin"))
        advanceUntilIdle()

        assertEquals(expected = listOf("goblin"), actual = repository.detailCalls)
        assertEquals(
            expected = mapOf(
                "goblin" to MonsterBriefModel(type = "humanoid", challengeRating = 0.25, imageUrl = null),
            ),
            actual = viewModel.state.value.briefs,
        )
    }

    @Test
    fun aFailedBriefIsTriedAgainTheNextTimeTheRowIsShown() = runTest(dispatcher) {
        val repository = FakeMonsterRepository(
            detailResults = listOf(DataResult.Failure(DataError.Network), DataResult.Success(PreviewMonsters.goblin)),
        )
        val viewModel = viewModel(repository = repository)
        advanceUntilIdle()

        viewModel.onAction(BestiaryAction.RowShown("goblin"))
        advanceUntilIdle()
        assertEquals(expected = emptyMap(), actual = viewModel.state.value.briefs)

        viewModel.onAction(BestiaryAction.RowShown("goblin"))
        advanceUntilIdle()

        assertEquals(expected = 2, actual = repository.detailCalls.size)
        assertEquals(expected = setOf("goblin"), actual = viewModel.state.value.briefs.keys)
    }

    @Test
    fun atMostFourBriefsLoadAtTheSameTime() = runTest(dispatcher) {
        val repository = GatedMonsterRepository()
        val viewModel = viewModel(repository = repository)
        advanceUntilIdle()

        repeat(10) { viewModel.onAction(BestiaryAction.RowShown("monster-$it")) }
        advanceUntilIdle()

        assertEquals(expected = MAX_PARALLEL_BRIEFS, actual = repository.running)
        assertEquals(expected = MAX_PARALLEL_BRIEFS, actual = repository.maxRunning)

        repository.gate.complete(Unit)
        advanceUntilIdle()

        assertEquals(expected = 10, actual = viewModel.state.value.briefs.size)
        assertEquals(expected = MAX_PARALLEL_BRIEFS, actual = repository.maxRunning)
    }
}

/** Detail requests wait on [gate], and the number running at once is recorded. */
private class GatedMonsterRepository : MonsterRepository {
    val gate = CompletableDeferred<Unit>()
    var running = 0
        private set
    var maxRunning = 0
        private set

    override suspend fun monsters(
        query: String,
        challengeRating: Double?,
    ): DataResult<List<MonsterSummaryModel>, DataError> = DataResult.Success(emptyList())

    override suspend fun monster(index: String): DataResult<MonsterModel, DataError> {
        running++
        maxRunning = maxOf(a = maxRunning, b = running)
        gate.await()
        running--
        return DataResult.Success(PreviewMonsters.goblin)
    }
}
