package com.bernardo.whitelabel.core.ui.theme

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PaperMarksTest {

    @Test
    fun theSameSizeAlwaysGivesTheSamePage() {
        assertEquals(paperMarks(width = 360f, height = 800f), paperMarks(width = 360f, height = 800f))
    }

    @Test
    fun largeWindowsStopGrowingTheNumberOfMarks() {
        assertEquals(
            paperMarks(width = 4000f, height = 3000f).fibers.size,
            paperMarks(width = 8000f, height = 6000f).fibers.size,
        )
        assertEquals(
            paperMarks(width = 4000f, height = 3000f).specks.size,
            paperMarks(width = 8000f, height = 6000f).specks.size,
        )
    }

    @Test
    fun anEmptyPageHasNoMarks() {
        val marks = paperMarks(width = 0f, height = 800f)

        assertTrue(marks.stains.isEmpty() && marks.fibers.isEmpty() && marks.specks.isEmpty())
    }
}
