package com.bernardo.whitelabel.sample.dnd.encounter.presentation

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.FakeMonsterRepository
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.PreviewMonsters
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.encounter.domain.Difficulty
import com.bernardo.whitelabel.sample.dnd.encounter.domain.EncounterEntryModel
import com.bernardo.whitelabel.sample.dnd.encounter.domain.PartyModel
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
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class EncounterViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private val goblin =
        EncounterEntryModel(index = "goblin", name = "Goblin", challengeRating = 0.25, xp = 50, count = 1)

    @Test
    fun startsWithAPartyOfFourFirstLevelCharactersAndNoMonsters() {
        val state = EncounterViewModel(FakeMonsterRepository()).state.value

        assertEquals(expected = PartyModel(size = 4, level = 1), actual = state.party)
        assertEquals(expected = emptyList(), actual = state.entries)
        assertEquals(expected = Difficulty.Trivial, actual = state.assessment.difficulty)
    }

    @Test
    fun partySizeAndLevelStayInsideTheirLimits() {
        val viewModel = EncounterViewModel(FakeMonsterRepository())

        viewModel.onAction(EncounterAction.SetPartySize(0))
        viewModel.onAction(EncounterAction.SetPartyLevel(99))
        assertEquals(expected = PartyModel(size = 1, level = 20), actual = viewModel.state.value.party)

        viewModel.onAction(EncounterAction.SetPartySize(99))
        viewModel.onAction(EncounterAction.SetPartyLevel(-3))
        assertEquals(expected = PartyModel(size = 10, level = 1), actual = viewModel.state.value.party)
    }

    @Test
    fun addingAMonsterLoadsItsXpAndShowsItWhileLoading() = runTest(dispatcher) {
        val viewModel = EncounterViewModel(FakeMonsterRepository())

        viewModel.onAction(EncounterAction.AddMonster(index = "goblin", name = "Goblin"))
        assertEquals(expected = listOf("Goblin"), actual = viewModel.state.value.loading)
        advanceUntilIdle()

        assertEquals(expected = emptyList(), actual = viewModel.state.value.loading)
        assertEquals(expected = listOf(goblin), actual = viewModel.state.value.entries)
        assertEquals(expected = 50, actual = viewModel.state.value.assessment.totalXp)
    }

    @Test
    fun addingTheSameMonsterAgainAddsACopyWithoutAnotherRequest() = runTest(dispatcher) {
        val repository = FakeMonsterRepository()
        val viewModel = EncounterViewModel(repository)
        viewModel.onAction(EncounterAction.AddMonster(index = "goblin", name = "Goblin"))
        advanceUntilIdle()

        viewModel.onAction(EncounterAction.AddMonster(index = "goblin", name = "Goblin"))
        advanceUntilIdle()

        assertEquals(expected = listOf(goblin.copy(count = 2)), actual = viewModel.state.value.entries)
        assertEquals(expected = listOf("goblin"), actual = repository.detailCalls)
    }

    @Test
    fun addingTheSameMonsterTwiceWhileItLoadsKeepsBothCopies() = runTest(dispatcher) {
        val viewModel = EncounterViewModel(FakeMonsterRepository())

        viewModel.onAction(EncounterAction.AddMonster(index = "goblin", name = "Goblin"))
        viewModel.onAction(EncounterAction.AddMonster(index = "goblin", name = "Goblin"))
        advanceUntilIdle()

        assertEquals(expected = listOf(goblin.copy(count = 2)), actual = viewModel.state.value.entries)
        assertEquals(expected = emptyList(), actual = viewModel.state.value.loading)
    }

    @Test
    fun aFailedLoadShowsTheErrorAndAddsNothing() = runTest(dispatcher) {
        val repository = FakeMonsterRepository(detailResults = listOf(DataResult.Failure(DataError.Network)))
        val viewModel = EncounterViewModel(repository)

        viewModel.onAction(EncounterAction.AddMonster(index = "goblin", name = "Goblin"))
        advanceUntilIdle()

        assertEquals(expected = DataError.Network, actual = viewModel.state.value.error)
        assertEquals(expected = emptyList(), actual = viewModel.state.value.entries)
        assertEquals(expected = emptyList(), actual = viewModel.state.value.loading)

        viewModel.onAction(EncounterAction.DismissError)
        assertNull(viewModel.state.value.error)
    }

    @Test
    fun countsChangeAndReachingZeroRemovesTheMonster() = runTest(dispatcher) {
        val viewModel = EncounterViewModel(FakeMonsterRepository())
        viewModel.onAction(EncounterAction.AddMonster(index = "goblin", name = "Goblin"))
        advanceUntilIdle()

        viewModel.onAction(EncounterAction.ChangeCount(index = "goblin", delta = +3))
        assertEquals(expected = 4, actual = viewModel.state.value.entries.single().count)

        viewModel.onAction(EncounterAction.ChangeCount(index = "goblin", delta = -3))
        assertEquals(expected = 1, actual = viewModel.state.value.entries.single().count)

        viewModel.onAction(EncounterAction.ChangeCount(index = "goblin", delta = -1))
        assertEquals(expected = emptyList(), actual = viewModel.state.value.entries)
    }

    @Test
    fun countsStopAtTheLimit() = runTest(dispatcher) {
        val viewModel = EncounterViewModel(FakeMonsterRepository())
        viewModel.onAction(EncounterAction.AddMonster(index = "goblin", name = "Goblin"))
        advanceUntilIdle()

        viewModel.onAction(EncounterAction.ChangeCount(index = "goblin", delta = +100))

        assertEquals(expected = MAX_COPIES, actual = viewModel.state.value.entries.single().count)
    }

    @Test
    fun removeAndClearEmptyTheEncounter() = runTest(dispatcher) {
        val viewModel = EncounterViewModel(FakeMonsterRepository())
        viewModel.onAction(EncounterAction.AddMonster(index = "goblin", name = "Goblin"))
        advanceUntilIdle()
        viewModel.onAction(EncounterAction.ChangeCount(index = "goblin", delta = +2))

        viewModel.onAction(EncounterAction.Remove("goblin"))
        assertEquals(expected = emptyList(), actual = viewModel.state.value.entries)

        viewModel.onAction(EncounterAction.AddMonster(index = "goblin", name = "Goblin"))
        advanceUntilIdle()
        viewModel.onAction(EncounterAction.Clear)
        assertEquals(expected = emptyList(), actual = viewModel.state.value.entries)
    }

    @Test
    fun recommendedRatingsFollowTheChosenDifficultyAndTheMonsters() = runTest(dispatcher) {
        val viewModel = EncounterViewModel(FakeMonsterRepository())
        assertNull(viewModel.state.value.recommendedRatings)

        viewModel.onAction(EncounterAction.SetRecommendation(Difficulty.Easy))
        assertEquals(
            expected = listOf(0.0, 0.125, 0.25, 0.5),
            actual = viewModel.state.value.recommendedRatings,
        )

        viewModel.onAction(EncounterAction.AddMonster(index = "goblin", name = "Goblin"))
        advanceUntilIdle()
        assertEquals(expected = listOf(0.0, 0.125, 0.25), actual = viewModel.state.value.recommendedRatings)

        viewModel.onAction(EncounterAction.SetRecommendation(null))
        assertNull(viewModel.state.value.recommendedRatings)
    }

    @Test
    fun theAssessmentFollowsThePartyAndTheMonsters() = runTest(dispatcher) {
        val viewModel = EncounterViewModel(FakeMonsterRepository())
        viewModel.onAction(EncounterAction.AddMonster(index = "goblin", name = "Goblin"))
        advanceUntilIdle()
        viewModel.onAction(EncounterAction.ChangeCount(index = "goblin", delta = +3))

        // Four goblins (200 XP, x2) against four first level characters.
        assertEquals(expected = Difficulty.Deadly, actual = viewModel.state.value.assessment.difficulty)

        viewModel.onAction(EncounterAction.SetPartyLevel(5))
        assertEquals(expected = Difficulty.Trivial, actual = viewModel.state.value.assessment.difficulty)
        assertEquals(expected = PreviewMonsters.goblin.xp * 4, actual = viewModel.state.value.assessment.totalXp)
    }
}
