package com.bernardo.whitelabel.core.ui.theme

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PaperMarksTest {

    @Test
    fun theSameSizeAlwaysGivesTheSamePage() {
        assertEquals(
            expected = paperMarks(width = 360f, height = 800f),
            actual = paperMarks(width = 360f, height = 800f),
        )
    }

    @Test
    fun largeWindowsStopGrowingTheNumberOfMarks() {
        assertEquals(
            expected = paperMarks(width = 4000f, height = 3000f).fibers.size,
            actual = paperMarks(width = 8000f, height = 6000f).fibers.size,
        )
        assertEquals(
            expected = paperMarks(width = 4000f, height = 3000f).specks.size,
            actual = paperMarks(width = 8000f, height = 6000f).specks.size,
        )
    }

    @Test
    fun anEmptyPageHasNoMarks() {
        val marks = paperMarks(width = 0f, height = 800f)

        assertTrue(marks.stains.isEmpty() && marks.fibers.isEmpty() && marks.specks.isEmpty())
    }
}
