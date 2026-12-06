package com.bernardo.whitelabel.core.ui.layout

import androidx.compose.foundation.HorizontalScrollbar
import androidx.compose.foundation.LocalScrollbarStyle
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.ScrollbarStyle
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal actual val scrollbarThickness: Dp = 8.dp

/** The system style with colors from the theme, so the bar is visible in light and in dark. */
@Composable
private fun themedStyle(): ScrollbarStyle {
    val color = MaterialTheme.colorScheme.onSurface
    return LocalScrollbarStyle.current.copy(
        thickness = scrollbarThickness,
        unhoverColor = color.copy(alpha = 0.3f),
        hoverColor = color.copy(alpha = 0.6f),
    )
}

@Composable
internal actual fun VerticalListScrollbar(state: LazyListState, modifier: Modifier) {
    VerticalScrollbar(adapter = rememberScrollbarAdapter(state), modifier = modifier, style = themedStyle())
}

@Composable
internal actual fun VerticalColumnScrollbar(state: ScrollState, modifier: Modifier) {
    VerticalScrollbar(adapter = rememberScrollbarAdapter(state), modifier = modifier, style = themedStyle())
}

@Composable
internal actual fun HorizontalListScrollbar(state: LazyListState, modifier: Modifier) {
    HorizontalScrollbar(adapter = rememberScrollbarAdapter(state), modifier = modifier, style = themedStyle())
}
