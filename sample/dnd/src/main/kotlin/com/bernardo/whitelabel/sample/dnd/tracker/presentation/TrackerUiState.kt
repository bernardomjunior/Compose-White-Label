package com.bernardo.whitelabel.sample.dnd.tracker.presentation

import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterModel
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.encounter.domain.EncounterEntryModel
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatCondition
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatModel

/** Everything the combat tracker shows. */
data class TrackerUiState(
    /** False until the saved fight is read. */
    val isLoaded: Boolean = false,
    val combat: CombatModel = CombatModel(),
    /** Saved characters that can be added to the fight. */
    val characters: List<CharacterModel> = emptyList(),
    /** Names of the monsters whose stat block is still loading. */
    val loading: List<String> = emptyList(),
    /** Why the last monster could not be added, until it is dismissed. */
    val error: DataError? = null,
)

sealed interface TrackerAction {
    /** Adds every copy of every monster of an encounter. */
    data class AddEncounter(val entries: List<EncounterEntryModel>) : TrackerAction

    /** Adds one copy of a bestiary monster. */
    data class AddMonster(val index: String, val name: String) : TrackerAction
    data class AddCharacter(val characterId: Long) : TrackerAction
    data object DismissError : TrackerAction

    /** An action that only changes the fight itself, with nothing to load first. */
    sealed interface CombatChange : TrackerAction

    data class SetInitiative(val id: Int, val initiative: Int?) : CombatChange
    data class Damage(val id: Int, val amount: Int) : CombatChange
    data class Heal(val id: Int, val amount: Int) : CombatChange
    data class ToggleCondition(val id: Int, val condition: CombatCondition) : CombatChange
    data class Remove(val id: Int) : CombatChange

    /** Rolls `d20 + Dexterity modifier` for everyone without an initiative. */
    data object RollInitiatives : CombatChange
    data object Start : CombatChange
    data object NextTurn : CombatChange
    data object End : CombatChange
    data object Clear : CombatChange
}
