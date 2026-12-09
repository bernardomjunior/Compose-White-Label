package com.bernardo.whitelabel.sample.dnd.character.domain

import com.bernardo.whitelabel.sample.dnd.common.domain.Ability
import com.bernardo.whitelabel.sample.dnd.common.domain.abilityModifier

/**
 * A saved level 1 character. It keeps everything its sheet needs (bonuses, hit die, proficiencies),
 * so the sheet works offline and does not change if the API data changes later. Derived values
 * (modifiers, hit points, armor class, skill bonuses) are computed, never stored.
 *
 * @param id 0 for a character not saved yet.
 */
data class CharacterModel(
    val id: Long = 0,
    val name: String,
    val race: CharacterOptionModel,
    val characterClass: CharacterOptionModel,
    val background: CharacterOptionModel,
    val method: ScoreMethod,
    val baseScores: Map<Ability, Int>,
    val racialBonuses: Map<Ability, Int>,
    val speed: Int,
    val hitDie: Int,
    val savingThrows: Set<Ability>,
    val skills: Set<Skill>,
    val equipment: List<EquipmentItemModel>,
    val equipmentChoices: List<String>,
) {
    val level: Int get() = 1

    /** +2 from level 1 to 4. */
    val proficiencyBonus: Int get() = 2

    /** Base score plus the racial bonus. */
    fun score(ability: Ability): Int = (baseScores[ability] ?: 0) + (racialBonuses[ability] ?: 0)

    fun modifier(ability: Ability): Int = abilityModifier(score(ability))

    /** Level 1: the full hit die plus the Constitution modifier, at least 1. */
    val maxHitPoints: Int get() = (hitDie + modifier(Ability.Constitution)).coerceAtLeast(1)

    /** Without armor: 10 plus the Dexterity modifier. */
    val armorClass: Int get() = 10 + modifier(Ability.Dexterity)

    val initiative: Int get() = modifier(Ability.Dexterity)

    fun savingThrow(ability: Ability): Int = modifier(ability) + if (ability in savingThrows) proficiencyBonus else 0

    fun skillBonus(skill: Skill): Int = modifier(skill.ability) + if (skill in skills) proficiencyBonus else 0

    val passivePerception: Int get() = 10 + skillBonus(Skill.Perception)
}

/** Skill rules for the builder: the background's skills are given, the class adds a choice. */
object SkillRules {

    /** The class skills still open once the background's skills are counted. */
    fun choosable(characterClass: ClassOptionModel, background: BackgroundOptionModel?): List<Skill> =
        characterClass.skillOptions.filterNot { background != null && it in background.skills }

    /** How many skills must be picked: the class count, or fewer if not enough are open. */
    fun required(characterClass: ClassOptionModel, background: BackgroundOptionModel?): Int = minOf(
        a = characterClass.skillCount,
        b = choosable(characterClass = characterClass, background = background).size,
    )

    fun isValid(chosen: Set<Skill>, characterClass: ClassOptionModel, background: BackgroundOptionModel?): Boolean =
        chosen.size == required(characterClass = characterClass, background = background) &&
            chosen.all { it in choosable(characterClass = characterClass, background = background) }
}

/** The race, class and background picked in the builder. */
data class CharacterOriginModel(
    val race: RaceOptionModel,
    val characterClass: ClassOptionModel,
    val background: BackgroundOptionModel,
)

/** Builds the character to save from the builder's choices. */
fun buildCharacter(
    name: String,
    origin: CharacterOriginModel,
    method: ScoreMethod,
    baseScores: Map<Ability, Int>,
    chosenSkills: Set<Skill>,
): CharacterModel = CharacterModel(
    name = name.trim(),
    race = origin.race.option,
    characterClass = origin.characterClass.option,
    background = origin.background.option,
    method = method,
    baseScores = baseScores,
    racialBonuses = origin.race.abilityBonuses,
    speed = origin.race.speed,
    hitDie = origin.characterClass.hitDie,
    savingThrows = origin.characterClass.savingThrows,
    skills = origin.background.skills + chosenSkills,
    equipment = origin.characterClass.equipment + origin.background.equipment,
    equipmentChoices = origin.characterClass.equipmentChoices,
)
