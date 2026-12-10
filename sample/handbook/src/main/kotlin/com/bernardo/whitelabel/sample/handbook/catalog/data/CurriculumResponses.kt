package com.bernardo.whitelabel.sample.handbook.catalog.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class TrackListResponse(@SerialName("tracks") val tracks: List<TrackResponse>)

@Serializable
internal data class TrackResponse(
    @SerialName("id") val id: String,
    @SerialName("title") val title: String,
    @SerialName("summary") val summary: String,
    @SerialName("lesson_count") val lessonCount: Int,
)

@Serializable
internal data class LessonListResponse(@SerialName("lessons") val lessons: List<LessonSummaryResponse>)

@Serializable
internal data class LessonSummaryResponse(
    @SerialName("id") val id: String,
    @SerialName("track_id") val trackId: String,
    @SerialName("title") val title: String,
    @SerialName("summary") val summary: String,
    @SerialName("difficulty") val difficulty: String,
    @SerialName("estimated_minutes") val estimatedMinutes: Int,
    @SerialName("tags") val tags: List<String> = emptyList(),
)

@Serializable
internal data class LessonResponse(
    @SerialName("id") val id: String,
    @SerialName("track_id") val trackId: String,
    @SerialName("track_title") val trackTitle: String,
    @SerialName("title") val title: String,
    @SerialName("summary") val summary: String,
    @SerialName("difficulty") val difficulty: String,
    @SerialName("estimated_minutes") val estimatedMinutes: Int,
    @SerialName("tags") val tags: List<String> = emptyList(),
    @SerialName("sections") val sections: List<LessonSectionResponse>,
)

@Serializable
internal data class LessonSectionResponse(
    @SerialName("type") val type: String,
    @SerialName("heading") val heading: String? = null,
    @SerialName("title") val title: String? = null,
    @SerialName("body") val body: String? = null,
    @SerialName("code") val code: String? = null,
    @SerialName("language") val language: String? = null,
    @SerialName("caption") val caption: String? = null,
    @SerialName("url") val url: String? = null,
    @SerialName("description") val description: String? = null,
)

@Serializable
internal data class BundledCurriculumResponse(
    @SerialName("tracks") val tracks: List<TrackResponse>,
    @SerialName("lessons") val lessons: List<LessonResponse>,
)
