package com.bernardo.whitelabel.sample.dnd.tracker.presentation

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.usecase.GetMonsterUseCase
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.FakeMonsterRepository
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.PreviewMonsters
import com.bernardo.whitelabel.sample.dnd.character.domain.usecase.ObserveCharactersUseCase
import com.bernardo.whitelabel.sample.dnd.character.presentation.FakeCharacterRepository
import com.bernardo.whitelabel.sample.dnd.character.presentation.PreviewCharacters
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.encounter.domain.EncounterEntryModel
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatCondition
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatModel
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatRepository
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatantKind
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatantModel
import com.bernardo.whitelabel.sample.dnd.tracker.domain.usecase.LoadCombatUseCase
import com.bernardo.whitelabel.sample.dnd.tracker.domain.usecase.SaveCombatUseCase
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
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class FakeCombatRepository(var stored: CombatModel = CombatModel()) : CombatRepository {
    val saves = mutableListOf<CombatModel>()
    override suspend fun load(): CombatModel = stored
    override suspend fun save(combat: CombatModel) {
        saves += combat
        stored = combat
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class TrackerViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private val goblin = PreviewMonsters.goblin
    private val goblinEntry = EncounterEntryModel(
        index = goblin.index,
        name = goblin.name,
        challengeRating = goblin.challengeRating,
        xp = goblin.xp,
        count = 1,
    )

    private fun viewModel(
        repository: CombatRepository = FakeCombatRepository(),
        monsters: FakeMonsterRepository = FakeMonsterRepository(),
        characters: FakeCharacterRepository = FakeCharacterRepository(),
        roll: () -> Int = { 10 },
    ) = TrackerViewModel(
        loadCombat = LoadCombatUseCase(repository),
        saveCombat = SaveCombatUseCase(repository),
        getMonster = GetMonsterUseCase(monsters),
        observeCharacters = ObserveCharactersUseCase(characters),
        rollD20 = roll,
    )

    @Test
    fun readsTheSavedFightOnStart() = runTest(dispatcher) {
        val saved = CombatModel().add(
            CombatantModel(
                id = 0,
                name = "Saved",
                kind = CombatantKind.Monster,
                maxHitPoints = 5,
                hitPoints = 5,
                initiative = 3,
                dexModifier = 0,
                armorClass = null,
            ),
        )
        val viewModel = viewModel(FakeCombatRepository(saved))
        assertFalse(viewModel.state.value.isLoaded)

        advanceUntilIdle()

        assertTrue(viewModel.state.value.isLoaded)
        assertEquals(expected = saved, actual = viewModel.state.value.combat)
    }

    @Test
    fun addingAnEncounterMakesANumberedCopyOfEachMonsterWithItsStats() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onAction(TrackerAction.AddEncounter(listOf(goblinEntry.copy(count = 2))))
        assertEquals(expected = listOf("Goblin"), actual = viewModel.state.value.loading)
        advanceUntilIdle()

        val combatants = viewModel.state.value.combat.combatants
        assertEquals(expected = listOf("Goblin 1", "Goblin 2"), actual = combatants.map { it.name })
        assertEquals(expected = listOf(7, 7), actual = combatants.map { it.maxHitPoints })
        // Dexterity 14 is a +2 modifier; the goblin's armor class is 15.
        assertEquals(expected = listOf(2, 2), actual = combatants.map { it.dexModifier })
        assertEquals(expected = listOf(15, 15), actual = combatants.map { it.armorClass })
        assertEquals(
            expected = listOf(CombatantKind.Monster, CombatantKind.Monster),
            actual = combatants.map { it.kind },
        )
        assertEquals(expected = emptyList(), actual = viewModel.state.value.loading)
    }

    @Test
    fun addingTheSameMonsterAgainContinuesTheNumbers() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onAction(TrackerAction.AddMonster(index = "goblin", name = "Goblin"))
        advanceUntilIdle()
        viewModel.onAction(TrackerAction.AddMonster(index = "goblin", name = "Goblin"))
        advanceUntilIdle()

        assertEquals(
            expected = listOf("Goblin", "Goblin 2"),
            actual = viewModel.state.value.combat.combatants.map { it.name },
        )
    }

    @Test
    fun aFailedLoadShowsTheErrorAndAddsNobody() = runTest(dispatcher) {
        val monsters = FakeMonsterRepository(detailResults = listOf(DataResult.Failure(DataError.Network)))
        val viewModel = viewModel(monsters = monsters)
        advanceUntilIdle()

        viewModel.onAction(TrackerAction.AddMonster(index = "goblin", name = "Goblin"))
        advanceUntilIdle()

        assertEquals(expected = DataError.Network, actual = viewModel.state.value.error)
        assertEquals(expected = emptyList(), actual = viewModel.state.value.combat.combatants)
        assertEquals(expected = emptyList(), actual = viewModel.state.value.loading)

        viewModel.onAction(TrackerAction.DismissError)
        assertNull(viewModel.state.value.error)
    }

    @Test
    fun aSavedCharacterJoinsWithItsHitPointsDexterityAndArmorClass() = runTest(dispatcher) {
        val elara = PreviewCharacters.elara.copy(id = 1)
        val viewModel = viewModel(characters = FakeCharacterRepository(listOf(elara)))
        advanceUntilIdle()
        assertEquals(expected = listOf(elara), actual = viewModel.state.value.characters)

        viewModel.onAction(TrackerAction.AddCharacter(1))
        advanceUntilIdle()

        val added = viewModel.state.value.combat.combatants.single()
        assertEquals(expected = elara.name, actual = added.name)
        assertEquals(expected = CombatantKind.Character, actual = added.kind)
        assertEquals(expected = elara.maxHitPoints, actual = added.maxHitPoints)
        assertEquals(expected = elara.maxHitPoints, actual = added.hitPoints)
        assertEquals(expected = elara.armorClass, actual = added.armorClass)
    }

    @Test
    fun anUnknownCharacterAddsNobody() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onAction(TrackerAction.AddCharacter(99))
        advanceUntilIdle()

        assertEquals(expected = emptyList(), actual = viewModel.state.value.combat.combatants)
    }

    @Test
    fun startingRollsTheMissingInitiativesAndGivesTheFirstTurn() = runTest(dispatcher) {
        val viewModel = viewModel(roll = { 12 })
        advanceUntilIdle()
        viewModel.onAction(TrackerAction.AddMonster(index = "goblin", name = "Goblin"))
        advanceUntilIdle()

        viewModel.onAction(TrackerAction.Start)
        advanceUntilIdle()

        val combat = viewModel.state.value.combat
        assertTrue(combat.started)
        // d20 12 plus the goblin's +2 Dexterity.
        assertEquals(expected = 14, actual = combat.combatants.single().initiative)
        assertEquals(expected = "Goblin", actual = combat.active?.name)
    }

    @Test
    fun damageHealingConditionsAndTurnsChangeTheFight() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()
        viewModel.onAction(TrackerAction.AddEncounter(listOf(goblinEntry.copy(count = 2))))
        advanceUntilIdle()
        viewModel.onAction(TrackerAction.Start)
        advanceUntilIdle()
        val first = viewModel.state.value.combat.active!!.id

        viewModel.onAction(TrackerAction.Damage(id = first, amount = 3))
        viewModel.onAction(TrackerAction.ToggleCondition(id = first, condition = CombatCondition.Prone))
        viewModel.onAction(TrackerAction.NextTurn)
        advanceUntilIdle()

        val combat = viewModel.state.value.combat
        assertEquals(expected = 4, actual = combat.combatants.first { it.id == first }.hitPoints)
        assertEquals(
            expected = setOf(CombatCondition.Prone),
            actual = combat.combatants.first { it.id == first }.conditions,
        )
        assertTrue(combat.active!!.id != first)

        viewModel.onAction(TrackerAction.Heal(id = first, amount = 99))
        viewModel.onAction(TrackerAction.SetInitiative(id = first, initiative = 1))
        viewModel.onAction(TrackerAction.Remove(combat.active!!.id))
        advanceUntilIdle()
        assertEquals(expected = 7, actual = viewModel.state.value.combat.combatants.single().hitPoints)
        assertEquals(expected = 1, actual = viewModel.state.value.combat.combatants.single().initiative)

        viewModel.onAction(TrackerAction.End)
        advanceUntilIdle()
        assertFalse(viewModel.state.value.combat.started)

        viewModel.onAction(TrackerAction.Clear)
        advanceUntilIdle()
        assertEquals(expected = CombatModel(), actual = viewModel.state.value.combat)
    }

    @Test
    fun everyChangeIsSavedAndTheLastSaveIsTheCurrentFight() = runTest(dispatcher) {
        val repository = FakeCombatRepository()
        val viewModel = viewModel(repository)
        advanceUntilIdle()

        viewModel.onAction(TrackerAction.AddMonster(index = "goblin", name = "Goblin"))
        advanceUntilIdle()
        viewModel.onAction(TrackerAction.Damage(id = 1, amount = 2))
        advanceUntilIdle()

        assertEquals(expected = 2, actual = repository.saves.size)
        assertEquals(expected = viewModel.state.value.combat, actual = repository.stored)
    }

    @Test
    fun changesMadeBeforeTheSavedFightLoadedAreAppliedToIt() = runTest(dispatcher) {
        val saved = CombatModel().add(
            CombatantModel(
                id = 0,
                name = "Saved",
                kind = CombatantKind.Monster,
                maxHitPoints = 5,
                hitPoints = 5,
                initiative = 3,
                dexModifier = 0,
                armorClass = null,
            ),
        )
        val viewModel = viewModel(FakeCombatRepository(saved))

        // Sent at once, before the first read finished.
        viewModel.onAction(TrackerAction.Damage(id = 1, amount = 2))
        advanceUntilIdle()

        assertEquals(expected = 3, actual = viewModel.state.value.combat.combatants.single().hitPoints)
    }
}
