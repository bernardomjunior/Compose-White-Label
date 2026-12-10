package com.bernardo.whitelabel.sample.handbook.catalog.data

import com.bernardo.whitelabel.sample.handbook.catalog.domain.DifficultyLevel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.LessonSectionModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class CurriculumMapperTest {

    @Test
    fun mapsTrackResponseToTrackModel() {
        val response = TrackResponse(
            id = "jetpack-compose",
            title = "Jetpack Compose",
            summary = "Declarative UI toolkit.",
            lessonCount = 3,
        )

        val model = response.toDomain()

        assertEquals(expected = "jetpack-compose", actual = model.id)
        assertEquals(expected = "Jetpack Compose", actual = model.title)
        assertEquals(expected = "Declarative UI toolkit.", actual = model.summary)
        assertEquals(expected = 3, actual = model.lessonCount)
    }

    @Test
    fun mapsDifficultyCaseInsensitivelyWithBeginnerFallback() {
        assertEquals(expected = DifficultyLevel.BEGINNER, actual = "beginner".toDifficultyLevel())
        assertEquals(expected = DifficultyLevel.INTERMEDIATE, actual = " Intermediate ".toDifficultyLevel())
        assertEquals(expected = DifficultyLevel.ADVANCED, actual = "ADVANCED".toDifficultyLevel())
        assertEquals(expected = DifficultyLevel.BEGINNER, actual = "unknown-level".toDifficultyLevel())
    }

    @Test
    fun mapsAllKnownSectionTypesAndSkipsUnknownOrIncompleteSections() {
        val response = LessonResponse(
            id = "kotlin-null-safety",
            trackId = "kotlin-for-android",
            trackTitle = "Kotlin for Android",
            title = "Null Safety",
            summary = "Summary text",
            difficulty = "INTERMEDIATE",
            estimatedMinutes = 7,
            tags = listOf("kotlin"),
            sections = listOf(
                LessonSectionResponse(type = "prose", heading = "  ", body = "Body text"),
                LessonSectionResponse(type = "tip", title = "Tip title", body = "Tip body"),
                LessonSectionResponse(type = "warning", title = "Warn title", body = "Warn body"),
                LessonSectionResponse(type = "code", code = "val x = 1", language = "", caption = "  "),
                LessonSectionResponse(
                    type = "reference",
                    title = "Kotlin Docs",
                    url = "https://kotlinlang.org",
                    description = "Official guide",
                ),
                LessonSectionResponse(type = "future-widget", body = "Ignored"),
                LessonSectionResponse(type = "tip", title = "Missing body"),
            ),
        )

        val lesson = response.toDomain()

        assertEquals(expected = DifficultyLevel.INTERMEDIATE, actual = lesson.difficulty)
        assertEquals(expected = 5, actual = lesson.sections.size)

        val prose = assertIs<LessonSectionModel.Prose>(lesson.sections[0])
        assertNull(prose.heading)
        assertEquals(expected = "Body text", actual = prose.body)

        val tip = assertIs<LessonSectionModel.Tip>(lesson.sections[1])
        assertEquals(expected = "Tip title", actual = tip.title)

        val warning = assertIs<LessonSectionModel.Warning>(lesson.sections[2])
        assertEquals(expected = "Warn title", actual = warning.title)

        val code = assertIs<LessonSectionModel.Code>(lesson.sections[3])
        assertEquals(expected = "kotlin", actual = code.language)
        assertNull(code.caption)

        val reference = assertIs<LessonSectionModel.Reference>(lesson.sections[4])
        assertEquals(expected = "https://kotlinlang.org", actual = reference.url)
        assertEquals(expected = "Official guide", actual = reference.description)
    }
}
