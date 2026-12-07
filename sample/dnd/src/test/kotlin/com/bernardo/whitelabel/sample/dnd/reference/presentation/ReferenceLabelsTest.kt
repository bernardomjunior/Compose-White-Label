package com.bernardo.whitelabel.sample.dnd.reference.presentation

import com.bernardo.whitelabel.sample.dnd.reference.domain.FactLabel
import kotlin.test.Test
import kotlin.test.assertEquals

class ReferenceLabelsTest {

    @Test
    fun everyFactHasALabel() {
        assertEquals(expected = FactLabel.entries.toSet(), actual = factLabels.keys)
    }
}
