package com.bernardo.whitelabel.sample.dnd.common.domain

/** The six ability scores, in the usual stat block order. [apiIndex] is the API's index (`str`, `dex`, ...). */
enum class Ability(val apiIndex: String) {
    Strength("str"),
    Dexterity("dex"),
    Constitution("con"),
    Intelligence("int"),
    Wisdom("wis"),
    Charisma("cha"),
    ;

    companion object {
        /** The ability with this API index, or null for an unknown one. */
        fun fromApiIndex(index: String): Ability? = entries.firstOrNull { it.apiIndex == index }
    }
}

/** The score whose modifier is +0. */
private const val NEUTRAL_SCORE = 10

/** How many score points make one point of modifier. */
private const val POINTS_PER_MODIFIER = 2

/** The 5e ability modifier: `floor((score - 10) / 2)`. */
fun abilityModifier(score: Int): Int = (score - NEUTRAL_SCORE).floorDiv(POINTS_PER_MODIFIER)
