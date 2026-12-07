package com.bernardo.whitelabel.sample.dnd.character.presentation

import com.bernardo.whitelabel.sample.dnd.character.domain.Skill
import kotlin.test.Test
import kotlin.test.assertEquals

class CharacterLabelsTest {

    @Test
    fun everySkillHasALabel() {
        assertEquals(expected = Skill.entries.toSet(), actual = skillLabels.keys)
    }
}
