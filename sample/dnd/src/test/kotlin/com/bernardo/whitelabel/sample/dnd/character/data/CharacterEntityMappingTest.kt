package com.bernardo.whitelabel.sample.dnd.character.data

import com.bernardo.whitelabel.sample.dnd.character.domain.EquipmentItemModel
import com.bernardo.whitelabel.sample.dnd.character.domain.ScoreMethod
import com.bernardo.whitelabel.sample.dnd.character.presentation.PreviewCharacters
import com.bernardo.whitelabel.sample.dnd.common.domain.Ability
import kotlin.test.Test
import kotlin.test.assertEquals

class CharacterEntityMappingTest {

    @Test
    fun aCharacterSurvivesTheRoundTrip() {
        val character = PreviewCharacters.elara.copy(
            equipment = listOf(
                EquipmentItemModel(name = "Arrow", quantity = 20),
                EquipmentItemModel(name = "Spellbook"),
            ),
        )

        assertEquals(expected = character, actual = character.toEntity(createdAt = 5).toCharacter())
    }

    @Test
    fun theTextColumnsAreReadable() {
        val entity = PreviewCharacters.elara.toEntity(createdAt = 5)

        assertEquals(expected = "8,14,13,15,12,10", actual = entity.baseScores)
        assertEquals(expected = "0,2,0,0,0,0", actual = entity.racialBonuses)
        assertEquals(expected = "int,wis", actual = entity.savingThrows)
        assertEquals(expected = "skill-arcana,skill-history,skill-insight,skill-religion", actual = entity.skills)
        assertEquals(
            // One item per line: the quantity, a tab, the name.
            expected = listOf("1\tSpellbook", "1\tClothes, common", "1\tPouch").joinToString("\n"),
            actual = entity.equipment,
        )
    }

    @Test
    fun damagedValuesFallBackInsteadOfFailing() {
        val damaged = PreviewCharacters.elara.toEntity(createdAt = 5).copy(
            method = "Rolled",
            baseScores = "15,x",
            savingThrows = "int,luck",
            skills = "skill-arcana,,skill-flying",
            equipment = listOf("Rope", "", "2\tTorch").joinToString("\n"),
        )

        val character = damaged.toCharacter()

        assertEquals(expected = ScoreMethod.Manual, actual = character.method)
        assertEquals(expected = 15, actual = character.baseScores[Ability.Strength])
        assertEquals(expected = 10, actual = character.baseScores[Ability.Dexterity])
        assertEquals(expected = setOf(Ability.Intelligence), actual = character.savingThrows)
        assertEquals(expected = 1, actual = character.skills.size)
        assertEquals(
            expected = listOf(EquipmentItemModel(name = "Rope"), EquipmentItemModel(name = "Torch", quantity = 2)),
            actual = character.equipment,
        )
    }
}
