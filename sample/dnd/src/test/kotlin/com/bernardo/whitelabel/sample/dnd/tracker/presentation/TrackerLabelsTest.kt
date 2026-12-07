package com.bernardo.whitelabel.sample.dnd.tracker.presentation

import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatCondition
import kotlin.test.Test
import kotlin.test.assertEquals

class TrackerLabelsTest {

    @Test
    fun everyConditionHasALabel() {
        assertEquals(expected = CombatCondition.entries.toSet(), actual = conditionLabels.keys)
    }
}
