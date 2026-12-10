package com.bernardo.whitelabel.sample.handbook.common.presentation

import androidx.compose.ui.platform.ClipEntry

/** Creates a platform [ClipEntry] carrying plain [text] for `LocalClipboard.setClipEntry`. */
internal expect fun plainTextClipEntry(label: String, text: String): ClipEntry
