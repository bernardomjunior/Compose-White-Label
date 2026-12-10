package com.bernardo.whitelabel.sample.handbook.catalog.domain

/** Full structured lesson shown in the lesson reader. */
data class LessonModel(
    val id: String,
    val trackId: String,
    val trackTitle: String,
    val title: String,
    val summary: String,
    val difficulty: DifficultyLevel,
    val estimatedMinutes: Int,
    val tags: List<String>,
    val sections: List<LessonSectionModel>,
)

/** One typed block inside a [LessonModel]. */
sealed interface LessonSectionModel {
    /** Explanatory paragraph with an optional section [heading]. */
    data class Prose(val heading: String?, val body: String) : LessonSectionModel

    /** Highlighted best-practice tip or callout. */
    data class Tip(val title: String, val body: String) : LessonSectionModel

    /** Pitfall or warning callout. */
    data class Warning(val title: String, val body: String) : LessonSectionModel

    /** Monospace code snippet with an optional [caption]. */
    data class Code(val code: String, val language: String, val caption: String?) : LessonSectionModel

    /** Link to external documentation. */
    data class Reference(val title: String, val url: String, val description: String?) : LessonSectionModel
}
