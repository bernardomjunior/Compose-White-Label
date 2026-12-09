package com.bernardo.whitelabel.sample.dnd.tracker.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.common.usecase.invoke
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterModel
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.usecase.GetMonsterUseCase
import com.bernardo.whitelabel.sample.dnd.character.domain.usecase.ObserveCharactersUseCase
import com.bernardo.whitelabel.sample.dnd.common.domain.Ability
import com.bernardo.whitelabel.sample.dnd.common.domain.abilityModifier
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatModel
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatantKind
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatantModel
import com.bernardo.whitelabel.sample.dnd.tracker.domain.numberedNames
import com.bernardo.whitelabel.sample.dnd.tracker.domain.usecase.LoadCombatUseCase
import com.bernardo.whitelabel.sample.dnd.tracker.domain.usecase.SaveCombatUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * The fight in progress. It is read from the device when the ViewModel starts and saved after every
 * change, so it survives closing the app. Monsters come from the bestiary (their detail, cached,
 * gives hit points, Dexterity and armor class) and characters from the saved characters.
 *
 * @param rollD20 gives a die roll from 1 to 20 (replaceable in tests).
 */
class TrackerViewModel(
    private val loadCombat: LoadCombatUseCase,
    private val saveCombat: SaveCombatUseCase,
    private val getMonster: GetMonsterUseCase,
    private val observeCharacters: ObserveCharactersUseCase,
    private val rollD20: () -> Int = { Random.nextInt(from = 1, until = 21) },
) : ViewModel() {

    private val _state = MutableStateFlow(TrackerUiState())
    val state: StateFlow<TrackerUiState> = _state.asStateFlow()

    /** Completes once the saved fight is read; changes wait for it so they never act on the empty start state. */
    private val loaded = CompletableDeferred<Unit>()

    init {
        viewModelScope.launch {
            val saved = loadCombat()
            _state.update { it.copy(combat = saved, isLoaded = true) }
            loaded.complete(Unit)
        }
        viewModelScope.launch {
            observeCharacters().collect { list -> _state.update { it.copy(characters = list) } }
        }
    }

    fun onAction(action: TrackerAction) {
        when (action) {
            is TrackerAction.AddEncounter -> action.entries.forEach {
                addMonster(index = it.index, name = it.name, count = it.count)
            }

            is TrackerAction.AddMonster -> addMonster(index = action.index, name = action.name, count = 1)

            is TrackerAction.AddCharacter -> addCharacter(action.characterId)

            TrackerAction.DismissError -> _state.update { it.copy(error = null) }

            is TrackerAction.CombatChange -> mutate { it.applying(action) }
        }
    }

    /** The fight after [action]. */
    private fun CombatModel.applying(action: TrackerAction.CombatChange): CombatModel = when (action) {
        is TrackerAction.SetInitiative -> setInitiative(id = action.id, initiative = action.initiative)

        is TrackerAction.Damage -> damage(id = action.id, amount = action.amount)

        is TrackerAction.Heal -> heal(id = action.id, amount = action.amount)

        is TrackerAction.ToggleCondition -> toggleCondition(id = action.id, condition = action.condition)

        is TrackerAction.Remove -> remove(action.id)

        TrackerAction.RollInitiatives -> rollMissingInitiatives(rollD20)

        // Starting rolls for whoever has no initiative yet, so the order is complete.
        TrackerAction.Start -> rollMissingInitiatives(rollD20).start()

        TrackerAction.NextTurn -> nextTurn()

        TrackerAction.End -> end()

        // Removes everyone and ends the fight.
        TrackerAction.Clear -> CombatModel()
    }

    private fun addMonster(index: String, name: String, count: Int) {
        _state.update { it.copy(loading = it.loading + name, error = null) }
        viewModelScope.launch {
            val result = getMonster(index)
            _state.update { it.copy(loading = it.loading - name) }
            when (result) {
                is DataResult.Success -> mutate { combat -> combat.addCopies(monster = result.value, count = count) }
                is DataResult.Failure -> _state.update { it.copy(error = result.error) }
            }
        }
    }

    private fun addCharacter(id: Long) {
        val character = _state.value.characters.firstOrNull { it.id == id } ?: return
        mutate { combat ->
            val name = numberedNames(base = character.name, existing = combat.combatants.map { it.name }, count = 1)
                .single()
            combat.add(
                CombatantModel(
                    id = 0,
                    name = name,
                    kind = CombatantKind.Character,
                    maxHitPoints = character.maxHitPoints,
                    hitPoints = character.maxHitPoints,
                    initiative = null,
                    dexModifier = character.modifier(Ability.Dexterity),
                    armorClass = character.armorClass,
                ),
            )
        }
    }

    private fun CombatModel.addCopies(monster: MonsterModel, count: Int): CombatModel {
        var result = this
        numberedNames(base = monster.name, existing = combatants.map { it.name }, count = count).forEach { name ->
            result = result.add(
                CombatantModel(
                    id = 0,
                    name = name,
                    kind = CombatantKind.Monster,
                    maxHitPoints = monster.hitPoints.coerceAtLeast(1),
                    hitPoints = monster.hitPoints,
                    initiative = null,
                    dexModifier = abilityModifier(monster.abilityScores.dexterity),
                    armorClass = monster.armorClass,
                ),
            )
        }
        return result
    }

    /** Applies [change] to the fight once it is loaded, shows the result and saves it. */
    private fun mutate(change: (CombatModel) -> CombatModel) {
        viewModelScope.launch {
            loaded.await()
            val updated = change(_state.value.combat)
            _state.update { it.copy(combat = updated) }
            saveCombat(updated)
        }
    }
}
