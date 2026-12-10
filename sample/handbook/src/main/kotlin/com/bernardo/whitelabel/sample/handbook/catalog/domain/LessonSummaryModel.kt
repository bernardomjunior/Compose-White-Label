package com.bernardo.whitelabel.sample.handbook.catalog.domain

/** Compact representation of a lesson shown in the catalog list. */
data class LessonSummaryModel(
    val id: String,
    val trackId: String,
    val title: String,
    val summary: String,
    val difficulty: DifficultyLevel,
    val estimatedMinutes: Int,
    val tags: List<String>,
)
