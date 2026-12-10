package com.bernardo.whitelabel.sample.handbook.catalog.data

import com.bernardo.whitelabel.sample.handbook.catalog.domain.DifficultyLevel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.LessonModel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.LessonSectionModel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.LessonSummaryModel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.TrackModel

private const val DEFAULT_CODE_LANGUAGE = "kotlin"

internal fun TrackResponse.toDomain(): TrackModel = TrackModel(
    id = id,
    title = title,
    summary = summary,
    lessonCount = lessonCount,
)

internal fun LessonSummaryResponse.toDomain(): LessonSummaryModel = LessonSummaryModel(
    id = id,
    trackId = trackId,
    title = title,
    summary = summary,
    difficulty = difficulty.toDifficultyLevel(),
    estimatedMinutes = estimatedMinutes,
    tags = tags,
)

internal fun LessonResponse.toSummary(): LessonSummaryModel = LessonSummaryModel(
    id = id,
    trackId = trackId,
    title = title,
    summary = summary,
    difficulty = difficulty.toDifficultyLevel(),
    estimatedMinutes = estimatedMinutes,
    tags = tags,
)

internal fun LessonResponse.toDomain(): LessonModel = LessonModel(
    id = id,
    trackId = trackId,
    trackTitle = trackTitle,
    title = title,
    summary = summary,
    difficulty = difficulty.toDifficultyLevel(),
    estimatedMinutes = estimatedMinutes,
    tags = tags,
    sections = sections.mapNotNull { it.toDomain() },
)

internal fun LessonSectionResponse.toDomain(): LessonSectionModel? = when (type.lowercase()) {
    "prose" -> toProseSection()
    "tip" -> toTipSection()
    "warning" -> toWarningSection()
    "code" -> toCodeSection()
    "reference" -> toReferenceSection()
    else -> null
}

private fun LessonSectionResponse.toProseSection(): LessonSectionModel.Prose? = body?.let {
    LessonSectionModel.Prose(
        heading = heading?.takeIf { text -> text.isNotBlank() },
        body = it,
    )
}

private fun LessonSectionResponse.toTipSection(): LessonSectionModel.Tip? =
    if (title != null && body != null) LessonSectionModel.Tip(title = title, body = body) else null

private fun LessonSectionResponse.toWarningSection(): LessonSectionModel.Warning? =
    if (title != null && body != null) LessonSectionModel.Warning(title = title, body = body) else null

private fun LessonSectionResponse.toCodeSection(): LessonSectionModel.Code? = code?.let {
    LessonSectionModel.Code(
        code = it,
        language = language?.takeIf { lang -> lang.isNotBlank() } ?: DEFAULT_CODE_LANGUAGE,
        caption = caption?.takeIf { text -> text.isNotBlank() },
    )
}

private fun LessonSectionResponse.toReferenceSection(): LessonSectionModel.Reference? =
    if (title != null && url != null) {
        LessonSectionModel.Reference(
            title = title,
            url = url,
            description = description?.takeIf { text -> text.isNotBlank() },
        )
    } else {
        null
    }

internal fun String.toDifficultyLevel(): DifficultyLevel = when (trim().uppercase()) {
    "BEGINNER" -> DifficultyLevel.BEGINNER
    "INTERMEDIATE" -> DifficultyLevel.INTERMEDIATE
    "ADVANCED" -> DifficultyLevel.ADVANCED
    else -> DifficultyLevel.BEGINNER
}
