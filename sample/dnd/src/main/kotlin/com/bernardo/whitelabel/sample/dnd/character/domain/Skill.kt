package com.bernardo.whitelabel.sample.dnd.character.domain

import com.bernardo.whitelabel.sample.dnd.common.domain.Ability

/**
 * The 18 skills of the 5e SRD and the ability each one uses. [apiIndex] is the index of the
 * matching proficiency in the API (`skill-athletics`).
 */
enum class Skill(val apiIndex: String, val ability: Ability) {
    Acrobatics(apiIndex = "skill-acrobatics", ability = Ability.Dexterity),
    AnimalHandling(apiIndex = "skill-animal-handling", ability = Ability.Wisdom),
    Arcana(apiIndex = "skill-arcana", ability = Ability.Intelligence),
    Athletics(apiIndex = "skill-athletics", ability = Ability.Strength),
    Deception(apiIndex = "skill-deception", ability = Ability.Charisma),
    History(apiIndex = "skill-history", ability = Ability.Intelligence),
    Insight(apiIndex = "skill-insight", ability = Ability.Wisdom),
    Intimidation(apiIndex = "skill-intimidation", ability = Ability.Charisma),
    Investigation(apiIndex = "skill-investigation", ability = Ability.Intelligence),
    Medicine(apiIndex = "skill-medicine", ability = Ability.Wisdom),
    Nature(apiIndex = "skill-nature", ability = Ability.Intelligence),
    Perception(apiIndex = "skill-perception", ability = Ability.Wisdom),
    Performance(apiIndex = "skill-performance", ability = Ability.Charisma),
    Persuasion(apiIndex = "skill-persuasion", ability = Ability.Charisma),
    Religion(apiIndex = "skill-religion", ability = Ability.Intelligence),
    SleightOfHand(apiIndex = "skill-sleight-of-hand", ability = Ability.Dexterity),
    Stealth(apiIndex = "skill-stealth", ability = Ability.Dexterity),
    Survival(apiIndex = "skill-survival", ability = Ability.Wisdom),
    ;

    companion object {
        /** The skill with this API proficiency index, or null when the index is not a skill. */
        fun fromApiIndex(index: String): Skill? = entries.firstOrNull { it.apiIndex == index }
    }
}
