package com.bernardo.whitelabel.sample.dnd.bestiary.presentation

import com.bernardo.whitelabel.sample.dnd.bestiary.domain.AbilityScoresModel
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterModel
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterSummaryModel
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterTraitModel

/** Hardcoded sample data for previews only. */
internal object PreviewMonsters {

    val summaries = listOf(
        MonsterSummaryModel(index = "goblin", name = "Goblin"),
        MonsterSummaryModel(index = "lion", name = "Lion"),
        MonsterSummaryModel(index = "tarrasque", name = "Tarrasque"),
        MonsterSummaryModel(index = "young-red-dragon", name = "Young Red Dragon"),
    )

    val goblin = MonsterModel(
        index = "goblin",
        name = "Goblin",
        size = "Small",
        type = "humanoid",
        subtype = "goblinoid",
        alignment = "neutral evil",
        armorClass = 15,
        hitPoints = 7,
        hitDice = "2d6",
        speeds = listOf("walk" to "30 ft."),
        abilityScores = AbilityScoresModel(
            strength = 8,
            dexterity = 14,
            constitution = 10,
            intelligence = 10,
            wisdom = 8,
            charisma = 8,
        ),
        challengeRating = 0.25,
        xp = 50,
        senses = listOf("darkvision" to "60 ft.", "passive_perception" to "9"),
        languages = "Common, Goblin",
        specialAbilities = listOf(
            MonsterTraitModel(
                name = "Nimble Escape",
                description = "The goblin can take the Disengage or Hide action as a bonus action " +
                    "on each of its turns.",
            ),
        ),
        actions = listOf(
            MonsterTraitModel(
                name = "Scimitar",
                description = "Melee Weapon Attack: +4 to hit, reach 5 ft., one target. " +
                    "Hit: 5 (1d6 + 2) slashing damage.",
            ),
            MonsterTraitModel(
                name = "Shortbow",
                description = "Ranged Weapon Attack: +4 to hit, range 80/320 ft., one target. " +
                    "Hit: 5 (1d6 + 2) piercing damage.",
            ),
        ),
        legendaryActions = emptyList(),
        reactions = emptyList(),
    )
}
