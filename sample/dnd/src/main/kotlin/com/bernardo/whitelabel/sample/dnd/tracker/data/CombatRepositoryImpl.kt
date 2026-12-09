package com.bernardo.whitelabel.sample.dnd.tracker.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatCondition
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatModel
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatRepository
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatantKind
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatantModel
import kotlinx.coroutines.flow.first
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * [CombatRepository] on DataStore Preferences: the whole fight is one JSON text. Damaged text, or
 * values from a newer version, give an empty fight instead of a crash.
 */
internal class CombatRepositoryImpl(private val dataStore: DataStore<Preferences>) : CombatRepository {

    override suspend fun load(): CombatModel {
        val text = dataStore.data.first()[COMBAT] ?: return CombatModel()
        return try {
            json.decodeFromString<CombatResponse>(text).toCombat()
        } catch (_: Exception) {
            CombatModel()
        }
    }

    override suspend fun save(combat: CombatModel) {
        dataStore.edit { it[COMBAT] = json.encodeToString(CombatResponse.from(combat)) }
    }

    private companion object {
        val COMBAT = stringPreferencesKey("combat")
        val json = Json { ignoreUnknownKeys = true }
    }
}

@Serializable
internal data class CombatResponse(
    @SerialName("combatants") val combatants: List<CombatantResponse> = emptyList(),
    @SerialName("started") val started: Boolean = false,
    @SerialName("round") val round: Int = 1,
    @SerialName("activeId") val activeId: Int? = null,
    @SerialName("nextId") val nextId: Int = 1,
) {
    fun toCombat(): CombatModel {
        // Ids must stay unique and below nextId, or new combatants could collide with saved ones.
        val list = combatants.map { it.toCombatant() }
        val safeNextId = maxOf(a = nextId, b = (list.maxOfOrNull { it.id } ?: 0) + 1)
        val active = activeId?.takeIf { id -> list.any { it.id == id } }
        return CombatModel(
            combatants = list,
            started = started && active != null,
            round = round.coerceAtLeast(1),
            activeId = active,
            nextId = safeNextId,
        )
    }

    companion object {
        fun from(combat: CombatModel) = CombatResponse(
            combatants = combat.combatants.map(CombatantResponse::from),
            started = combat.started,
            round = combat.round,
            activeId = combat.activeId,
            nextId = combat.nextId,
        )
    }
}

@Serializable
internal data class CombatantResponse(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String,
    @SerialName("kind") val kind: String,
    @SerialName("maxHitPoints") val maxHitPoints: Int,
    @SerialName("hitPoints") val hitPoints: Int,
    @SerialName("initiative") val initiative: Int? = null,
    @SerialName("dexModifier") val dexModifier: Int = 0,
    @SerialName("armorClass") val armorClass: Int? = null,
    @SerialName("conditions") val conditions: List<String> = emptyList(),
) {
    fun toCombatant() = CombatantModel(
        id = id,
        name = name,
        kind = CombatantKind.entries.firstOrNull { it.name == kind } ?: CombatantKind.Monster,
        maxHitPoints = maxHitPoints.coerceAtLeast(1),
        hitPoints = hitPoints.coerceIn(minimumValue = 0, maximumValue = maxHitPoints.coerceAtLeast(1)),
        initiative = initiative,
        dexModifier = dexModifier,
        armorClass = armorClass,
        conditions = conditions.mapNotNull { name -> CombatCondition.entries.firstOrNull { it.name == name } }.toSet(),
    )

    companion object {
        fun from(combatant: CombatantModel) = CombatantResponse(
            id = combatant.id,
            name = combatant.name,
            kind = combatant.kind.name,
            maxHitPoints = combatant.maxHitPoints,
            hitPoints = combatant.hitPoints,
            initiative = combatant.initiative,
            dexModifier = combatant.dexModifier,
            armorClass = combatant.armorClass,
            conditions = combatant.conditions.map { it.name },
        )
    }
}
