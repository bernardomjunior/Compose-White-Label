package com.bernardo.whitelabel.sample.dnd.encounter.presentation

import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.encounter.domain.Difficulty
import com.bernardo.whitelabel.sample.dnd.encounter.domain.EncounterAssessmentModel
import com.bernardo.whitelabel.sample.dnd.encounter.domain.EncounterEntryModel
import com.bernardo.whitelabel.sample.dnd.encounter.domain.PartyModel
import com.bernardo.whitelabel.sample.dnd.encounter.domain.assessEncounter
import com.bernardo.whitelabel.sample.dnd.encounter.domain.fittingChallengeRatings

/** Everything the encounter builder shows. */
data class EncounterUiState(
    val party: PartyModel = PartyModel(size = 4, level = 1),
    val entries: List<EncounterEntryModel> = emptyList(),
    /** Names of the monsters whose stat block (and so XP) is still loading. */
    val loading: List<String> = emptyList(),
    /** Why the last monster could not be added, until it is dismissed. */
    val error: DataError? = null,
    /** The difficulty the monster picker recommends for, or null for no recommendation. */
    val recommendFor: Difficulty? = null,
) {
    /**
     * Challenge ratings of which one more monster makes the encounter [recommendFor], counting the
     * monsters already chosen. Null when nothing is recommended for.
     */
    val recommendedRatings: List<Double>?
        get() = recommendFor?.let { fittingChallengeRatings(party = party, entries = entries, target = it) }

    /** Worked out from the party and the monsters, never stored. */
    val assessment: EncounterAssessmentModel get() = assessEncounter(party = party, entries = entries)
}

sealed interface EncounterAction {
    data class SetPartySize(val size: Int) : EncounterAction
    data class SetPartyLevel(val level: Int) : EncounterAction

    /** Adds one copy of a bestiary monster, loading its XP the first time. */
    data class AddMonster(val index: String, val name: String) : EncounterAction

    /** Changes the number of copies of a monster by [delta]; going to 0 removes it. */
    data class ChangeCount(val index: String, val delta: Int) : EncounterAction
    data class Remove(val index: String) : EncounterAction
    data object Clear : EncounterAction

    /** Picks the difficulty the monster picker recommends for (null: any monster). */
    data class SetRecommendation(val difficulty: Difficulty?) : EncounterAction
    data object DismissError : EncounterAction
}
