package com.bernardo.whitelabel.sample.dnd.character.presentation.builder

import com.bernardo.whitelabel.sample.dnd.character.domain.AbilityScoreRules
import com.bernardo.whitelabel.sample.dnd.character.domain.BackgroundOptionModel
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterModel
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterOptionModel
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterOriginModel
import com.bernardo.whitelabel.sample.dnd.character.domain.ClassOptionModel
import com.bernardo.whitelabel.sample.dnd.character.domain.RaceOptionModel
import com.bernardo.whitelabel.sample.dnd.character.domain.ScoreMethod
import com.bernardo.whitelabel.sample.dnd.character.domain.Skill
import com.bernardo.whitelabel.sample.dnd.character.domain.SkillRules
import com.bernardo.whitelabel.sample.dnd.character.domain.buildCharacter
import com.bernardo.whitelabel.sample.dnd.common.domain.Ability
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError

/** The builder's steps, in order. */
enum class BuilderStep { Race, Class, Background, Abilities, Skills, Review }

/** A list of races, classes or backgrounds to pick from. */
sealed interface OptionList {
    data object Loading : OptionList
    data class Ready(val options: List<CharacterOptionModel>) : OptionList
    data class Failed(val error: DataError) : OptionList
}

/** The picked race, class or background, whose details load after the pick. */
sealed interface Picked<out T> {
    data object None : Picked<Nothing>
    data class Loading(val index: String) : Picked<Nothing>
    data class Ready<T>(val index: String, val value: T) : Picked<T>
    data class Failed(val index: String, val error: DataError) : Picked<Nothing>
}

/** The picked API index, whatever its loading state. */
val Picked<*>.index: String?
    get() = when (this) {
        Picked.None -> null
        is Picked.Loading -> index
        is Picked.Ready -> index
        is Picked.Failed -> index
    }

fun <T> Picked<T>.valueOrNull(): T? = (this as? Picked.Ready)?.value

/** The details at [index]: none without a selection, loading until a request has answered. */
private fun <T> Map<String, Picked<T>>.pickedAt(index: String?): Picked<T> =
    if (index == null) Picked.None else this[index] ?: Picked.Loading(index)

/**
 * The builder's state. Every option's details are loaded as soon as its list loads, so each row can
 * show them; [raceDetails], [classDetails] and [backgroundDetails] hold them by API index, and the
 * `selected…` fields say which row is picked.
 */
data class CharacterBuilderUiState(
    val step: BuilderStep = BuilderStep.Race,
    val races: OptionList = OptionList.Loading,
    val classes: OptionList = OptionList.Loading,
    val backgrounds: OptionList = OptionList.Loading,
    val raceDetails: Map<String, Picked<RaceOptionModel>> = emptyMap(),
    val classDetails: Map<String, Picked<ClassOptionModel>> = emptyMap(),
    val backgroundDetails: Map<String, Picked<BackgroundOptionModel>> = emptyMap(),
    val selectedRace: String? = null,
    val selectedClass: String? = null,
    val selectedBackground: String? = null,
    val method: ScoreMethod = ScoreMethod.StandardArray,
    val scores: Map<Ability, Int> = AbilityScoreRules.initialScores(ScoreMethod.StandardArray),
    val skills: Set<Skill> = emptySet(),
    val name: String = "",
    val isSaving: Boolean = false,
    /** Set once the character is saved; the route then shows it. */
    val savedId: Long? = null,
) {
    /** The picked race and its loading state. */
    val race: Picked<RaceOptionModel> get() = raceDetails.pickedAt(selectedRace)

    val characterClass: Picked<ClassOptionModel> get() = classDetails.pickedAt(selectedClass)

    val background: Picked<BackgroundOptionModel> get() = backgroundDetails.pickedAt(selectedBackground)

    /** Point-buy points still to spend, or null for the other methods. */
    val pointsLeft: Int?
        get() = if (method == ScoreMethod.PointBuy) {
            AbilityScoreRules.pointsSpent(scores)?.let { AbilityScoreRules.POINT_BUY_BUDGET - it }
        } else {
            null
        }

    val skillsRequired: Int
        get() = characterClass.valueOrNull()?.let {
            SkillRules.required(characterClass = it, background = background.valueOrNull())
        }
            ?: 0

    val skillsValid: Boolean
        get() {
            val chosenClass = characterClass.valueOrNull() ?: return false
            return SkillRules.isValid(
                chosen = skills,
                characterClass = chosenClass,
                background = background.valueOrNull(),
            )
        }

    /** Whether [step] has what it needs (the review is never "complete": it ends with saving). */
    fun isComplete(step: BuilderStep): Boolean = when (step) {
        BuilderStep.Race -> race is Picked.Ready
        BuilderStep.Class -> characterClass is Picked.Ready
        BuilderStep.Background -> background is Picked.Ready
        BuilderStep.Abilities -> AbilityScoreRules.isValid(method = method, scores = scores)
        BuilderStep.Skills -> skillsValid
        BuilderStep.Review -> false
    }

    /** A step can be opened once every step before it is complete. */
    fun isReachable(step: BuilderStep): Boolean = BuilderStep.entries.take(step.ordinal).all(::isComplete)

    /** The character as it would be saved (with the name typed so far), once every step is complete. */
    val preview: CharacterModel?
        get() {
            val chosenRace = race.valueOrNull() ?: return null
            val chosenClass = characterClass.valueOrNull() ?: return null
            val chosenBackground = background.valueOrNull() ?: return null
            if (!AbilityScoreRules.isValid(method = method, scores = scores) || !skillsValid) return null
            return buildCharacter(
                name = name,
                origin = CharacterOriginModel(
                    race = chosenRace,
                    characterClass = chosenClass,
                    background = chosenBackground,
                ),
                method = method,
                baseScores = scores,
                chosenSkills = skills,
            )
        }

    val canSave: Boolean get() = name.isNotBlank() && !isSaving && savedId == null && preview != null
}

sealed interface CharacterBuilderAction {
    /** Opens a step from the step list; ignored while the step is not reachable yet. */
    data class StepSelected(val step: BuilderStep) : CharacterBuilderAction

    /** Picking a race, class or background also moves to the next step once its details are in. */
    data class RacePicked(val index: String) : CharacterBuilderAction
    data class ClassPicked(val index: String) : CharacterBuilderAction
    data class BackgroundPicked(val index: String) : CharacterBuilderAction
    data class MethodSelected(val method: ScoreMethod) : CharacterBuilderAction

    /** Standard array: give [value] to [ability] (swapping with the ability that had it). */
    data class ScoreAssigned(val ability: Ability, val value: Int) : CharacterBuilderAction

    /** Point buy and manual: raise or lower a score by one. */
    data class ScoreChanged(val ability: Ability, val delta: Int) : CharacterBuilderAction
    data class SkillToggled(val skill: Skill) : CharacterBuilderAction
    data class NameChanged(val name: String) : CharacterBuilderAction
    data object Save : CharacterBuilderAction

    /** Reloads whatever failed to load (lists and option details). */
    data object Retry : CharacterBuilderAction
}
