package com.bernardo.whitelabel.sample.dnd.tracker.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CombatTest {

    private fun creature(
        name: String,
        initiative: Int?,
        dex: Int = 0,
        hp: Int = 10,
        kind: CombatantKind = CombatantKind.Monster,
    ) = CombatantModel(
        id = 0,
        name = name,
        kind = kind,
        maxHitPoints = 10,
        hitPoints = hp,
        initiative = initiative,
        dexModifier = dex,
        armorClass = 12,
    )

    private fun combatOf(vararg creatures: CombatantModel): CombatModel =
        creatures.fold(CombatModel()) { combat, c -> combat.add(c) }

    private fun CombatModel.names() = order.map { it.name }

    private fun CombatModel.idOf(name: String) = combatants.first { it.name == name }.id

    @Test
    fun addingGivesEachCreatureItsOwnId() {
        val combat = combatOf(creature(name = "A", initiative = 1), creature(name = "B", initiative = 2))

        assertEquals(expected = listOf(1, 2), actual = combat.combatants.map { it.id })
        assertEquals(expected = 3, actual = combat.nextId)
    }

    @Test
    fun theOrderIsHighestInitiativeFirst() {
        val combat = combatOf(
            creature(name = "Low", initiative = 5),
            creature(name = "High", initiative = 18),
            creature(name = "Mid", initiative = 12),
        )

        assertEquals(expected = listOf("High", "Mid", "Low"), actual = combat.names())
    }

    @Test
    fun tiesGoToTheHigherDexterityThenToWhoWasAddedFirst() {
        val combat = combatOf(
            creature(name = "First", initiative = 10, dex = 1),
            creature(name = "Quick", initiative = 10, dex = 3),
            creature(name = "Second", initiative = 10, dex = 1),
        )

        assertEquals(expected = listOf("Quick", "First", "Second"), actual = combat.names())
    }

    @Test
    fun noInitiativeGoesLast() {
        val combat = combatOf(
            creature(name = "Unrolled", initiative = null),
            creature(name = "Rolled", initiative = -2),
        )

        assertEquals(expected = listOf("Rolled", "Unrolled"), actual = combat.names())
    }

    @Test
    fun rollingFillsInOnlyTheMissingInitiativesWithTheDexterityBonus() {
        val combat = combatOf(
            creature(name = "Set", initiative = 7),
            creature(name = "Missing", initiative = null, dex = 2),
        )

        val rolled = combat.rollMissingInitiatives { 15 }

        assertEquals(expected = 7, actual = rolled.combatants.first { it.name == "Set" }.initiative)
        assertEquals(expected = 17, actual = rolled.combatants.first { it.name == "Missing" }.initiative)
    }

    @Test
    fun damageAndHealingStayBetweenZeroAndTheMaximum() {
        val combat = combatOf(creature(name = "A", initiative = 1, hp = 6))
        val id = combat.idOf("A")

        assertEquals(expected = 1, actual = combat.damage(id = id, amount = 5).combatants.single().hitPoints)
        assertEquals(expected = 0, actual = combat.damage(id = id, amount = 50).combatants.single().hitPoints)
        assertEquals(expected = 10, actual = combat.heal(id = id, amount = 50).combatants.single().hitPoints)
        assertEquals(expected = 6, actual = combat.damage(id = id, amount = -3).combatants.single().hitPoints)
        assertEquals(expected = 6, actual = combat.heal(id = id, amount = -3).combatants.single().hitPoints)
        assertTrue(combat.damage(id = id, amount = 6).combatants.single().isDefeated)
    }

    @Test
    fun addingClampsHitPointsToTheMaximum() {
        val combat = combatOf(creature(name = "A", initiative = 1, hp = 99))

        assertEquals(expected = 10, actual = combat.combatants.single().hitPoints)
    }

    @Test
    fun conditionsToggleOnAndOff() {
        val combat = combatOf(creature(name = "A", initiative = 1))
        val id = combat.idOf("A")

        val poisoned = combat
            .toggleCondition(id = id, condition = CombatCondition.Poisoned)
            .toggleCondition(id = id, condition = CombatCondition.Prone)
        assertEquals(
            expected = setOf(CombatCondition.Poisoned, CombatCondition.Prone),
            actual = poisoned.combatants.single().conditions,
        )

        val cured = poisoned.toggleCondition(id = id, condition = CombatCondition.Poisoned)
        assertEquals(expected = setOf(CombatCondition.Prone), actual = cured.combatants.single().conditions)
    }

    @Test
    fun startingGivesTheFirstTurnToTheHighestInitiative() {
        val combat = combatOf(creature(name = "Slow", initiative = 3), creature(name = "Fast", initiative = 19)).start()

        assertTrue(combat.started)
        assertEquals(expected = 1, actual = combat.round)
        assertEquals(expected = "Fast", actual = combat.active?.name)
    }

    @Test
    fun startingWithNoCombatantsDoesNothing() {
        assertEquals(expected = CombatModel(), actual = CombatModel().start())
    }

    @Test
    fun turnsGoAroundAndAddOneRoundAfterTheLast() {
        var combat = combatOf(
            creature(name = "A", initiative = 20),
            creature(name = "B", initiative = 10),
            creature(name = "C", initiative = 5),
        ).start()

        combat = combat.nextTurn()
        assertEquals(expected = "B" to 1, actual = combat.active?.name to combat.round)
        combat = combat.nextTurn()
        assertEquals(expected = "C" to 1, actual = combat.active?.name to combat.round)
        combat = combat.nextTurn()
        assertEquals(expected = "A" to 2, actual = combat.active?.name to combat.round)
    }

    @Test
    fun nextTurnDoesNothingBeforeTheFightStarts() {
        val combat = combatOf(creature(name = "A", initiative = 20), creature(name = "B", initiative = 10))

        assertEquals(expected = combat, actual = combat.nextTurn())
    }

    @Test
    fun defeatedMonstersAreSkippedButCharactersAtZeroAreNot() {
        var combat = combatOf(
            creature(name = "Hero", initiative = 20, kind = CombatantKind.Character, hp = 0),
            creature(name = "Dead goblin", initiative = 15, hp = 0),
            creature(name = "Ogre", initiative = 10),
        ).start()

        assertEquals(expected = "Hero", actual = combat.active?.name)
        combat = combat.nextTurn()
        assertEquals(expected = "Ogre", actual = combat.active?.name)
        combat = combat.nextTurn()
        assertEquals(expected = "Hero", actual = combat.active?.name)
        assertEquals(expected = 2, actual = combat.round)
    }

    @Test
    fun whenEveryoneIsADefeatedMonsterTheTurnStillMovesOn() {
        val combat = combatOf(
            creature(name = "A", initiative = 20, hp = 0),
            creature(name = "B", initiative = 10, hp = 0),
        ).start()

        val next = combat.nextTurn()

        assertEquals(expected = "B", actual = next.active?.name)
        assertEquals(expected = 1, actual = next.round)
    }

    @Test
    fun removingTheActiveCreaturePassesTheTurnToTheNextOne() {
        val combat = combatOf(
            creature(name = "A", initiative = 20),
            creature(name = "B", initiative = 10),
            creature(name = "C", initiative = 5),
        ).start()

        val afterA = combat.remove(combat.idOf("A"))
        assertEquals(expected = "B", actual = afterA.active?.name)

        val afterC = combat.nextTurn().nextTurn().let { it.remove(it.idOf("C")) }
        assertEquals(expected = "A", actual = afterC.active?.name)
    }

    @Test
    fun removingSomeoneElseKeepsTheActiveTurn() {
        val combat = combatOf(creature(name = "A", initiative = 20), creature(name = "B", initiative = 10)).start()

        assertEquals(expected = "A", actual = combat.remove(combat.idOf("B")).active?.name)
    }

    @Test
    fun removingTheLastCreatureLeavesNoActiveTurn() {
        val combat = combatOf(creature(name = "A", initiative = 20)).start()

        assertNull(combat.remove(combat.idOf("A")).activeId)
    }

    @Test
    fun endingKeepsTheCreatures() {
        val combat = combatOf(creature(name = "A", initiative = 20), creature(name = "B", initiative = 10))
            .start()
            .nextTurn()
            .nextTurn()

        val ended = combat.end()
        assertEquals(expected = false, actual = ended.started)
        assertEquals(expected = 1, actual = ended.round)
        assertNull(ended.activeId)
        assertEquals(expected = 2, actual = ended.combatants.size)
    }

    @Test
    fun namesAreNumberedOnlyWhenNeeded() {
        assertEquals(
            expected = listOf("Goblin"),
            actual = numberedNames(base = "Goblin", existing = emptyList(), count = 1),
        )
        assertEquals(
            expected = listOf("Goblin 1", "Goblin 2", "Goblin 3"),
            actual = numberedNames(base = "Goblin", existing = emptyList(), count = 3),
        )
        assertEquals(
            expected = listOf("Goblin 2"),
            actual = numberedNames(base = "Goblin", existing = listOf("Goblin"), count = 1),
        )
        assertEquals(
            expected = listOf("Goblin 4", "Goblin 5"),
            actual = numberedNames(base = "Goblin", existing = listOf("Goblin 1", "Goblin 3", "Ogre"), count = 2),
        )
        assertEquals(
            expected = listOf("Goblin"),
            actual = numberedNames(base = "Goblin", existing = listOf("Goblin Chief"), count = 1),
        )
        assertEquals(
            expected = emptyList(),
            actual = numberedNames(base = "Goblin", existing = emptyList(), count = 0),
        )
    }
}
