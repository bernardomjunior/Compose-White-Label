package com.bernardo.whitelabel.core.ui.theme

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LeatherMarksTest {

    @Test
    fun theSameSizeAlwaysGivesTheSameHide() {
        assertEquals(
            expected = leatherMarks(width = 360f, height = 100f),
            actual = leatherMarks(width = 360f, height = 100f),
        )
    }

    @Test
    fun largePiecesGetACoarserGrainInsteadOfEverMorePebbles() {
        assertTrue(leatherMarks(width = 4000f, height = 3000f).pebbles.size < 3300)
    }

    @Test
    fun anEmptyPieceHasNoMarks() {
        val marks = leatherMarks(width = 0f, height = 100f)

        assertTrue(marks.patches.isEmpty() && marks.pebbles.isEmpty())
    }
}
