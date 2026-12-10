package com.bernardo.whitelabel.sample.handbook.common.presentation

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.ClipEntry
import java.awt.datatransfer.StringSelection

@OptIn(ExperimentalComposeUiApi::class)
internal actual fun plainTextClipEntry(label: String, text: String): ClipEntry = ClipEntry(StringSelection(text))
