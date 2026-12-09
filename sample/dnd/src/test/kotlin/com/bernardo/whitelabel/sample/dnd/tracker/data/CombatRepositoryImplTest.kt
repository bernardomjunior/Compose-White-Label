package com.bernardo.whitelabel.sample.dnd.tracker.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatCondition
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatModel
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatantKind
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatantModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class CombatRepositoryImplTest {

    private val key = stringPreferencesKey("combat")

    private fun sample(): CombatModel = CombatModel()
        .add(
            CombatantModel(
                id = 0,
                name = "Elara",
                kind = CombatantKind.Character,
                maxHitPoints = 9,
                hitPoints = 4,
                initiative = 17,
                dexModifier = 2,
                armorClass = 12,
            ),
        )
        .add(
            CombatantModel(
                id = 0,
                name = "Goblin",
                kind = CombatantKind.Monster,
                maxHitPoints = 7,
                hitPoints = 7,
                initiative = null,
                dexModifier = -1,
                armorClass = null,
                conditions = setOf(CombatCondition.Prone),
            ),
        )
        .start()
        .nextTurn()

    @Test
    fun nothingSavedGivesAnEmptyFight() = runTest {
        assertEquals(expected = CombatModel(), actual = CombatRepositoryImpl(InMemoryPreferences()).load())
    }

    @Test
    fun aSavedFightComesBackExactly() = runTest {
        val store = InMemoryPreferences()
        val combat = sample()

        CombatRepositoryImpl(store).save(combat)

        assertEquals(expected = combat, actual = CombatRepositoryImpl(store).load())
    }

    @Test
    fun damagedTextGivesAnEmptyFight() = runTest {
        val store = InMemoryPreferences()
        store.edit { it[key] = "{not json" }

        assertEquals(expected = CombatModel(), actual = CombatRepositoryImpl(InMemoryPreferences()).load())
    }

    @Test
    fun unknownKindsAndConditionsAreHandledAndValuesAreRepaired() = runTest {
        val store = InMemoryPreferences()
        store.edit {
            it[key] = """
                {"combatants":[
                  {"id":5,"name":"Odd","kind":"Dragon","maxHitPoints":10,"hitPoints":99,"conditions":["Prone","Sleepy"],"extra":1}
                ],"started":true,"round":0,"activeId":42,"nextId":1}
            """.trimIndent()
        }

        val combat = CombatRepositoryImpl(store).load()

        val odd = combat.combatants.single()
        assertEquals(expected = CombatantKind.Monster, actual = odd.kind)
        assertEquals(expected = 10, actual = odd.hitPoints)
        assertEquals(expected = setOf(CombatCondition.Prone), actual = odd.conditions)
        // The active id points at nobody, so the fight is not started; the next id cannot collide with 5.
        assertEquals(expected = false, actual = combat.started)
        assertEquals(expected = null, actual = combat.activeId)
        assertEquals(expected = 1, actual = combat.round)
        assertEquals(expected = 6, actual = combat.nextId)
    }
}

/** A [DataStore] that keeps its [Preferences] in memory. */
private class InMemoryPreferences : DataStore<Preferences> {
    private val state = MutableStateFlow<Preferences>(emptyPreferences())

    override val data: Flow<Preferences> = state

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
        val updated = transform(state.value)
        state.value = updated
        return updated
    }
}
