package com.bernardo.whitelabel.sample.dnd.spellbook.presentation

import com.bernardo.whitelabel.sample.dnd.spellbook.domain.Spell
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellSummary

/** Hardcoded sample data for previews and tests only. */
internal object PreviewSpells {

    val summaries = listOf(
        SpellSummary(index = "fire-bolt", name = "Fire Bolt", level = 0),
        SpellSummary(index = "magic-missile", name = "Magic Missile", level = 1),
        SpellSummary(index = "fireball", name = "Fireball", level = 3),
        SpellSummary(index = "wish", name = "Wish", level = 9),
    )

    val fireball = Spell(
        index = "fireball",
        name = "Fireball",
        level = 3,
        school = "Evocation",
        castingTime = "1 action",
        range = "150 feet",
        components = listOf("V", "S", "M"),
        material = "A tiny ball of bat guano and sulfur.",
        duration = "Instantaneous",
        concentration = false,
        ritual = false,
        description = listOf(
            "A bright streak flashes from your pointing finger to a point you choose within range " +
                "and then blossoms with a low roar into an explosion of flame.",
            "The fire spreads around corners.",
        ),
        higherLevel = listOf(
            "When you cast this spell using a spell slot of 4th level or higher, the damage " +
                "increases by 1d6 for each slot level above 3rd.",
        ),
        classes = listOf("Sorcerer", "Wizard"),
    )
}
