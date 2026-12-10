package com.bernardo.whitelabel.sample.handbook.catalog.presentation

import com.bernardo.whitelabel.sample.handbook.catalog.domain.DifficultyLevel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.LessonModel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.LessonSectionModel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.LessonSummaryModel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.TrackModel

/** Sample curriculum data used by `@PreviewLightDark` previews in the catalog feature. */
internal object PreviewCurriculum {

    val tracks: List<TrackModel> = listOf(
        TrackModel(
            id = "kotlin-for-android",
            title = "Kotlin for Android",
            summary = "Null safety, sealed hierarchies, and idiomatic Kotlin.",
            lessonCount = 2,
        ),
        TrackModel(
            id = "jetpack-compose",
            title = "Jetpack Compose",
            summary = "Declarative UI, state hoisting, modifiers, and Material 3.",
            lessonCount = 3,
        ),
        TrackModel(
            id = "coroutines-flow",
            title = "Coroutines & Flow",
            summary = "Structured concurrency and reactive state streams.",
            lessonCount = 2,
        ),
    )

    val lessons: List<LessonSummaryModel> = listOf(
        LessonSummaryModel(
            id = "kotlin-null-safety",
            trackId = "kotlin-for-android",
            title = "Null Safety, Safe Calls & Smart Casts",
            summary = "Eliminate NullPointerExceptions at compile time with nullable types and Elvis defaults.",
            difficulty = DifficultyLevel.BEGINNER,
            estimatedMinutes = 6,
            tags = listOf("kotlin", "null-safety"),
        ),
        LessonSummaryModel(
            id = "compose-state-hoisting",
            trackId = "jetpack-compose",
            title = "State Hoisting & Unidirectional Data Flow",
            summary = "Keep composables reusable and previewable by hoisting state up and passing events down.",
            difficulty = DifficultyLevel.INTERMEDIATE,
            estimatedMinutes = 8,
            tags = listOf("compose", "state"),
        ),
        LessonSummaryModel(
            id = "coroutines-stateflow-sharedflow",
            trackId = "coroutines-flow",
            title = "StateFlow, SharedFlow & SharingStarted",
            summary = "Convert cold Flows into lifecycle-aware hot state streams cleanly.",
            difficulty = DifficultyLevel.ADVANCED,
            estimatedMinutes = 10,
            tags = listOf("flow", "stateflow"),
        ),
    )

    val lessonDetail: LessonModel = LessonModel(
        id = "kotlin-null-safety",
        trackId = "kotlin-for-android",
        trackTitle = "Kotlin for Android",
        title = "Null Safety, Safe Calls & Smart Casts",
        summary = "Eliminate NullPointerExceptions at compile time with nullable types and Elvis defaults.",
        difficulty = DifficultyLevel.BEGINNER,
        estimatedMinutes = 6,
        tags = listOf("kotlin", "null-safety", "smart-casts"),
        sections = listOf(
            LessonSectionModel.Prose(
                heading = "Non-null by default",
                body = "Kotlin separates nullable references (String?) from non-null references (String), " +
                    "catching missing null checks at compile time.",
            ),
            LessonSectionModel.Code(
                code = """
                    fun greet(name: String?): String {
                        val safe = name?.trim().orEmpty()
                        return if (safe.isEmpty()) "Welcome!" else "Hello, ${'$'}safe!"
                    }
                """.trimIndent(),
                language = "kotlin",
                caption = "Safe calls and default values",
            ),
            LessonSectionModel.Tip(
                title = "Prefer Elvis with early return",
                body = "Combining ?: return with a local val smart-casts the variable for the rest of the function.",
            ),
            LessonSectionModel.Warning(
                title = "Avoid the !! operator",
                body = "Not-null assertions bypass compiler checks and crash at runtime if an assumption changes.",
            ),
            LessonSectionModel.Reference(
                title = "Kotlin Docs: Null safety",
                url = "https://kotlinlang.org/docs/null-safety.html",
                description = "Official guide to nullable types, safe calls, and the Elvis operator.",
            ),
        ),
    )
}
