package com.bernardo.whitelabel.sample.handbook.catalog.domain

/** Combined tracks and filtered lessons returned for the catalog screen. */
data class CatalogModel(val tracks: List<TrackModel>, val lessons: List<LessonSummaryModel>)
