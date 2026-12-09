package com.bernardo.whitelabel.sample.dnd.tracker.domain

/** The 15 conditions of the 5e rules a combatant can be under. */
enum class CombatCondition {
    Blinded,
    Charmed,
    Deafened,
    Exhaustion,
    Frightened,
    Grappled,
    Incapacitated,
    Invisible,
    Paralyzed,
    Petrified,
    Poisoned,
    Prone,
    Restrained,
    Stunned,
    Unconscious,
}

enum class CombatantKind { Monster, Character }

/**
 * One creature in the fight.
 *
 * @param id unique inside a [CombatModel] (given by [CombatModel.add]).
 * @param initiative the initiative total (the roll plus [dexModifier]), or null when not set yet.
 * @param dexModifier breaks ties between equal initiatives (higher goes first).
 * @param armorClass shown for reference, null when unknown.
 */
data class CombatantModel(
    val id: Int,
    val name: String,
    val kind: CombatantKind,
    val maxHitPoints: Int,
    val hitPoints: Int,
    val initiative: Int?,
    val dexModifier: Int,
    val armorClass: Int?,
    val conditions: Set<CombatCondition> = emptySet(),
) {
    val isDefeated: Boolean get() = hitPoints <= 0
}

/**
 * A fight: the combatants, the round and whose turn it is. Immutable: every change returns a new
 * [CombatModel], so the rules are plain functions that are easy to test.
 *
 * @param activeId the combatant whose turn it is, null until the fight [started].
 */
data class CombatModel(
    val combatants: List<CombatantModel> = emptyList(),
    val started: Boolean = false,
    val round: Int = 1,
    val activeId: Int? = null,
    val nextId: Int = 1,
) {
    /**
     * Turn order: highest initiative first, then highest Dexterity modifier, then who was added first.
     * No initiative goes last.
     */
    val order: List<CombatantModel>
        get() = combatants.sortedWith(
            compareByDescending<CombatantModel> { it.initiative ?: Int.MIN_VALUE }
                .thenByDescending { it.dexModifier }
                .thenBy { it.id },
        )

    val active: CombatantModel? get() = combatants.firstOrNull { it.id == activeId }

    /** Adds a creature; [draft]'s own id is ignored. */
    fun add(draft: CombatantModel): CombatModel = copy(
        combatants = combatants + draft.copy(
            id = nextId,
            hitPoints = draft.hitPoints.coerceIn(minimumValue = 0, maximumValue = draft.maxHitPoints),
        ),
        nextId = nextId + 1,
    )

    fun setInitiative(id: Int, initiative: Int?): CombatModel = change(id) { it.copy(initiative = initiative) }

    /** Takes [amount] hit points away (never below 0). A negative amount does nothing. */
    fun damage(id: Int, amount: Int): CombatModel =
        change(id) { it.copy(hitPoints = (it.hitPoints - amount.coerceAtLeast(0)).coerceAtLeast(0)) }

    /** Gives back [amount] hit points (never above the maximum). A negative amount does nothing. */
    fun heal(id: Int, amount: Int): CombatModel =
        change(id) { it.copy(hitPoints = (it.hitPoints + amount.coerceAtLeast(0)).coerceAtMost(it.maxHitPoints)) }

    fun toggleCondition(id: Int, condition: CombatCondition): CombatModel = change(id) {
        it.copy(conditions = if (condition in it.conditions) it.conditions - condition else it.conditions + condition)
    }

    /** Fills in the initiative of everyone who has none: `d20 + Dexterity modifier`, with [rollD20] giving the d20. */
    fun rollMissingInitiatives(rollD20: () -> Int): CombatModel = copy(
        combatants = combatants.map {
            if (it.initiative == null) it.copy(initiative = rollD20() + it.dexModifier) else it
        },
    )

    /** Removes a creature. If it was the active one, the turn passes to whoever comes next. */
    fun remove(id: Int): CombatModel {
        val remaining = combatants.filterNot { it.id == id }
        val newActive = when {
            activeId != id -> activeId

            else -> {
                val ordered = order
                val position = ordered.indexOfFirst { it.id == id }
                ordered.drop(position + 1).firstOrNull()?.id ?: ordered.firstOrNull { it.id != id }?.id
            }
        }
        return copy(combatants = remaining, activeId = newActive.takeIf { remaining.isNotEmpty() })
    }

    /** Starts round 1 with the first creature in [order]. Nothing happens without combatants. */
    fun start(): CombatModel {
        val first = order.firstOrNull() ?: return this
        return copy(started = true, round = 1, activeId = first.id)
    }

    /**
     * Passes the turn to the next creature in [order]; after the last one a new round starts.
     * Defeated monsters are skipped (a character at 0 hit points still takes turns, for death saves).
     * If everyone would be skipped, the turn goes to the next creature anyway.
     */
    fun nextTurn(): CombatModel {
        val ordered = order
        val current = ordered.indexOfFirst { it.id == activeId }
        return when {
            !started || ordered.isEmpty() -> this

            // No valid active creature (should not happen): begin again from the first one.
            current < 0 -> copy(activeId = ordered.first().id)

            else -> advance(ordered = ordered, current = current)
        }
    }

    /** Ends the fight: back to round 1 with no active turn. Combatants stay as they are. */
    fun end(): CombatModel = copy(started = false, round = 1, activeId = null)
}

private fun CombatModel.change(id: Int, transform: (CombatantModel) -> CombatantModel): CombatModel =
    copy(combatants = combatants.map { if (it.id == id) transform(it) else it })

/**
 * Gives the turn to the first creature after [current] in [ordered] that may act, wrapping around
 * (which starts a new round). Defeated monsters may not act; if nobody may, it moves one step.
 */
private fun CombatModel.advance(ordered: List<CombatantModel>, current: Int): CombatModel {
    val steps = (1..ordered.size).firstOrNull { step ->
        val candidate = ordered[(current + step) % ordered.size]
        !(candidate.isDefeated && candidate.kind == CombatantKind.Monster)
    } ?: 1
    val wrapped = current + steps >= ordered.size
    return copy(activeId = ordered[(current + steps) % ordered.size].id, round = if (wrapped) round + 1 else round)
}

/**
 * Names for [count] new copies of [base], given the names already in the fight: `Goblin` alone, or
 * `Goblin 1`, `Goblin 2`, ... continuing after the highest number in use (a plain `Goblin` counts as 1).
 */
fun numberedNames(base: String, existing: List<String>, count: Int): List<String> {
    val inUse = existing.mapNotNull { name ->
        when {
            name == base -> 1
            name.startsWith("$base ") -> name.removePrefix("$base ").toIntOrNull()
            else -> null
        }
    }
    val start = (inUse.maxOrNull() ?: 0) + 1
    return when {
        count <= 0 -> emptyList()
        inUse.isEmpty() && count == 1 -> listOf(base)
        else -> (start until start + count).map { "$base $it" }
    }
}
