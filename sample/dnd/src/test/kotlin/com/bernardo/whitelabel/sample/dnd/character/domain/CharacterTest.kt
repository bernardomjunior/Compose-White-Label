package com.bernardo.whitelabel.sample.dnd.character.domain

import com.bernardo.whitelabel.sample.dnd.character.presentation.PreviewCharacters
import com.bernardo.whitelabel.sample.dnd.common.domain.Ability
import kotlin.test.Test
import kotlin.test.assertEquals

class CharacterTest {

    // Elf wizard acolyte: STR 8, DEX 14 (+2 elf), CON 13, INT 15, WIS 12, CHA 10; Arcana and History picked.
    private val elara = PreviewCharacters.elara

    @Test
    fun scoresIncludeRacialBonuses() {
        assertEquals(expected = 16, actual = elara.score(Ability.Dexterity))
        assertEquals(expected = 3, actual = elara.modifier(Ability.Dexterity))
        assertEquals(expected = -1, actual = elara.modifier(Ability.Strength))
    }

    @Test
    fun levelOneNumbers() {
        assertEquals(expected = 7, actual = elara.maxHitPoints) // d6 + CON +1
        assertEquals(expected = 13, actual = elara.armorClass) // 10 + DEX +3
        assertEquals(expected = 3, actual = elara.initiative)
        assertEquals(expected = 2, actual = elara.proficiencyBonus)
        assertEquals(expected = 11, actual = elara.passivePerception) // 10 + WIS +1, not proficient
    }

    @Test
    fun proficiencyAddsToSavesAndSkills() {
        assertEquals(expected = 4, actual = elara.savingThrow(Ability.Intelligence))
        assertEquals(expected = -1, actual = elara.savingThrow(Ability.Strength))
        assertEquals(expected = 4, actual = elara.skillBonus(Skill.Arcana))
        assertEquals(expected = 3, actual = elara.skillBonus(Skill.Insight)) // from the background
        assertEquals(expected = 3, actual = elara.skillBonus(Skill.Stealth)) // DEX, not proficient
    }

    @Test
    fun hitPointsAreAtLeastOne() {
        val frail = elara.copy(baseScores = elara.baseScores + (Ability.Constitution to 1))
        assertEquals(expected = 1, actual = frail.maxHitPoints)
    }

    @Test
    fun buildingMergesBackgroundSkillsAndEquipmentAndTrimsTheName() {
        val built = buildCharacter(
            name = "  Elara ",
            origin = CharacterOriginModel(
                race = PreviewCharacters.elf,
                characterClass = PreviewCharacters.wizard,
                background = PreviewCharacters.acolyte,
            ),
            method = ScoreMethod.StandardArray,
            baseScores = PreviewCharacters.wizardScores,
            chosenSkills = setOf(Skill.Arcana, Skill.History),
        )

        assertEquals(expected = "Elara", actual = built.name)
        assertEquals(
            expected = setOf(Skill.Arcana, Skill.History, Skill.Insight, Skill.Religion),
            actual = built.skills,
        )
        assertEquals(
            expected = listOf("Spellbook", "Clothes, common", "Pouch"),
            actual = built.equipment.map { it.name },
        )
        assertEquals(expected = 30, actual = built.speed)
        assertEquals(expected = 6, actual = built.hitDie)
    }

    @Test
    fun backgroundSkillsAreNotChoosableAgain() {
        val wizard = PreviewCharacters.wizard
        val acolyte = PreviewCharacters.acolyte

        assertEquals(
            expected = listOf(Skill.Arcana, Skill.History, Skill.Investigation, Skill.Medicine),
            actual = SkillRules.choosable(characterClass = wizard, background = acolyte),
        )
        assertEquals(expected = 2, actual = SkillRules.required(characterClass = wizard, background = acolyte))
        assertEquals(
            expected = true,
            actual = SkillRules.isValid(
                chosen = setOf(Skill.Arcana, Skill.Medicine),
                characterClass = wizard,
                background = acolyte,
            ),
        )
        assertEquals(
            expected = false,
            actual = SkillRules.isValid(
                chosen = setOf(Skill.Arcana, Skill.Insight),
                characterClass = wizard,
                background = acolyte,
            ),
        )
        assertEquals(
            expected = false,
            actual = SkillRules.isValid(chosen = setOf(Skill.Arcana), characterClass = wizard, background = acolyte),
        )
    }

    @Test
    fun fewerOpenSkillsThanTheCountLowersWhatIsRequired() {
        val narrow = PreviewCharacters.wizard.copy(skillOptions = listOf(Skill.Insight, Skill.Religion, Skill.Arcana))

        assertEquals(
            expected = 1,
            actual = SkillRules.required(characterClass = narrow, background = PreviewCharacters.acolyte),
        )
        assertEquals(
            expected = true,
            actual = SkillRules.isValid(
                chosen = setOf(Skill.Arcana),
                characterClass = narrow,
                background = PreviewCharacters.acolyte,
            ),
        )
    }
}
