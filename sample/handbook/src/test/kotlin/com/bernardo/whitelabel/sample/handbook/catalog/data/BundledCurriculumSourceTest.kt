package com.bernardo.whitelabel.sample.handbook.catalog.data

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class BundledCurriculumSourceTest {

    private val validBundleJson = """
        {
          "tracks": [
            { "id": "kotlin-for-android", "title": "Kotlin for Android", "summary": "Basics", "lesson_count": 1 }
          ],
          "lessons": []
        }
    """.trimIndent()

    @Test
    fun loadsAndCachesDecodedBundleAfterFirstRead() = runTest {
        var reads = 0
        val source = ResourceBundledCurriculumSource { path ->
            assertEquals(expected = BUNDLED_CURRICULUM_PATH, actual = path)
            reads++
            validBundleJson.encodeToByteArray()
        }

        val first = assertNotNull(source.load())
        val second = assertNotNull(source.load())

        assertEquals(expected = 1, actual = reads)
        assertEquals(expected = first, actual = second)
        assertEquals(expected = 1, actual = first.tracks.size)
    }

    @Test
    fun returnsNullWhenResourceCannotBeDecoded() = runTest {
        val source = ResourceBundledCurriculumSource { "{invalid-json".encodeToByteArray() }

        assertNull(source.load())
    }
}
