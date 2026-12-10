package com.bernardo.whitelabel.sample.handbook.common.presentation

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics

/** Marks a section title, so screen readers can jump from heading to heading. */
internal fun Modifier.heading(): Modifier = semantics { heading() }
