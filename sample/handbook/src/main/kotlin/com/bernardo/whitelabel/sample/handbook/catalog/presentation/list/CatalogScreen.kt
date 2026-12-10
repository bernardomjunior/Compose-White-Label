package com.bernardo.whitelabel.sample.handbook.catalog.presentation.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.bernardo.whitelabel.core.ui.components.AppTopBarLayout
import com.bernardo.whitelabel.core.ui.components.EmptyState
import com.bernardo.whitelabel.core.ui.components.ErrorState
import com.bernardo.whitelabel.core.ui.components.LoadingState
import com.bernardo.whitelabel.core.ui.components.pageListItemColors
import com.bernardo.whitelabel.core.ui.layout.AppLazyColumn
import com.bernardo.whitelabel.core.ui.layout.AppLazyRow
import com.bernardo.whitelabel.core.ui.theme.PreviewTheme
import com.bernardo.whitelabel.sample.handbook.catalog.domain.DifficultyLevel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.LessonSummaryModel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.TrackModel
import com.bernardo.whitelabel.sample.handbook.catalog.presentation.DifficultyBadge
import com.bernardo.whitelabel.sample.handbook.catalog.presentation.PreviewCurriculum
import com.bernardo.whitelabel.sample.handbook.catalog.presentation.label
import com.bernardo.whitelabel.sample.handbook.common.domain.DataError
import com.bernardo.whitelabel.sample.handbook.common.presentation.components.FilterMenuChip
import com.bernardo.whitelabel.sample.handbook.common.presentation.components.SearchField
import com.bernardo.whitelabel.sample.handbook.common.presentation.components.SettingsActionIcon
import com.bernardo.whitelabel.sample.handbook.common.presentation.message
import com.bernardo.whitelabel.sample.handbook.generated.resources.Res
import com.bernardo.whitelabel.sample.handbook.generated.resources.action_retry
import com.bernardo.whitelabel.sample.handbook.generated.resources.catalog_difficulty_any
import com.bernardo.whitelabel.sample.handbook.generated.resources.catalog_empty_message
import com.bernardo.whitelabel.sample.handbook.generated.resources.catalog_empty_title
import com.bernardo.whitelabel.sample.handbook.generated.resources.catalog_lesson_count
import com.bernardo.whitelabel.sample.handbook.generated.resources.catalog_lesson_meta
import com.bernardo.whitelabel.sample.handbook.generated.resources.catalog_reading_time
import com.bernardo.whitelabel.sample.handbook.generated.resources.catalog_search_placeholder
import com.bernardo.whitelabel.sample.handbook.generated.resources.catalog_track_all
import com.bernardo.whitelabel.sample.handbook.generated.resources.error_title
import com.bernardo.whitelabel.sample.handbook.generated.resources.learn_title
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Curriculum catalog screen with search, track filter chips, difficulty filter, and lesson list.
 * Stateless: state in, actions out.
 *
 * @param selectedLessonId lesson currently open in the detail pane (highlighted on wide windows).
 * @param onOpenSettings shows a settings button in the top bar when non-null.
 */
@Composable
fun CatalogScreen(
    state: CatalogUiState,
    onAction: (CatalogAction) -> Unit,
    onLessonClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    selectedLessonId: String? = null,
    onOpenSettings: (() -> Unit)? = null,
) {
    val list = state.list
    val trackTitles = state.tracks.associate { it.id to it.title }
    val activeTrack = state.tracks.firstOrNull { it.id == state.selectedTrackId }

    AppTopBarLayout(
        title = stringResource(Res.string.learn_title),
        subtitle = if (list is CatalogListState.Content) {
            pluralStringResource(
                resource = Res.plurals.catalog_lesson_count,
                quantity = list.lessons.size,
                list.lessons.size,
            )
        } else {
            null
        },
        actions = { SettingsActionIcon(onOpenSettings) },
        modifier = modifier,
    ) {
        SearchField(
            query = state.query,
            onQueryChange = { onAction(CatalogAction.QueryChanged(it)) },
            placeholder = stringResource(Res.string.catalog_search_placeholder),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        )
        CatalogFilterRow(
            tracks = state.tracks,
            selectedTrackId = state.selectedTrackId,
            selectedDifficulty = state.selectedDifficulty,
            onTrackSelect = { onAction(CatalogAction.TrackSelected(it)) },
            onDifficultySelect = { onAction(CatalogAction.DifficultySelected(it)) },
            modifier = Modifier.padding(top = 8.dp),
        )
        if (activeTrack != null) {
            SelectedTrackCard(
                track = activeTrack,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }
        Box(modifier = Modifier.weight(1f)) {
            when (list) {
                CatalogListState.Loading -> LoadingState()

                CatalogListState.Empty -> EmptyState(
                    title = stringResource(Res.string.catalog_empty_title),
                    message = stringResource(Res.string.catalog_empty_message),
                )

                is CatalogListState.Error -> ErrorState(
                    title = stringResource(Res.string.error_title),
                    message = list.error.message(),
                    retryLabel = stringResource(Res.string.action_retry),
                    onRetry = { onAction(CatalogAction.Retry) },
                )

                is CatalogListState.Content -> LessonList(
                    lessons = list.lessons,
                    trackTitles = trackTitles,
                    selectedLessonId = selectedLessonId,
                    onLessonClick = onLessonClick,
                )
            }
        }
    }
}

@Composable
private fun CatalogFilterRow(
    tracks: List<TrackModel>,
    selectedTrackId: String?,
    selectedDifficulty: DifficultyLevel?,
    onTrackSelect: (String?) -> Unit,
    onDifficultySelect: (DifficultyLevel?) -> Unit,
    modifier: Modifier = Modifier,
) {
    AppLazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "difficulty") {
            FilterMenuChip(
                selected = selectedDifficulty,
                options = DifficultyLevel.entries,
                optionLabel = { it.label() },
                anyLabel = stringResource(Res.string.catalog_difficulty_any),
                onSelect = onDifficultySelect,
            )
        }
        if (tracks.isNotEmpty()) {
            item(key = "all-tracks") {
                FilterChip(
                    selected = selectedTrackId == null,
                    onClick = { onTrackSelect(null) },
                    label = { Text(stringResource(Res.string.catalog_track_all)) },
                )
            }
            items(items = tracks, key = { it.id }) { track ->
                val selected = track.id == selectedTrackId
                FilterChip(
                    selected = selected,
                    onClick = { onTrackSelect(if (selected) null else track.id) },
                    label = { Text(track.title) },
                )
            }
        }
    }
}

@Composable
private fun SelectedTrackCard(track: TrackModel, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = pluralStringResource(
                        resource = Res.plurals.catalog_lesson_count,
                        quantity = track.lessonCount,
                        track.lessonCount,
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = track.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LessonList(
    lessons: List<LessonSummaryModel>,
    trackTitles: Map<String, String>,
    selectedLessonId: String?,
    onLessonClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    AppLazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items(items = lessons, key = { it.id }) { lesson ->
            val trackTitle = trackTitles[lesson.trackId]
            ListItem(
                colors = pageListItemColors(),
                selected = lesson.id == selectedLessonId,
                onClick = { onLessonClick(lesson.id) },
                modifier = Modifier.fillMaxWidth(),
                overlineContent = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DifficultyBadge(difficulty = lesson.difficulty)
                        Text(
                            text = if (trackTitle != null) {
                                stringResource(Res.string.catalog_lesson_meta, trackTitle, lesson.estimatedMinutes)
                            } else {
                                stringResource(Res.string.catalog_reading_time, lesson.estimatedMinutes)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                supportingContent = {
                    Text(
                        text = lesson.summary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
            ) {
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun CatalogScreenLoadingPreview() {
    PreviewTheme {
        Surface {
            CatalogScreen(
                state = CatalogUiState(),
                onAction = {},
                onLessonClick = {},
                onOpenSettings = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CatalogScreenContentPreview() {
    PreviewTheme {
        Surface {
            CatalogScreen(
                state = CatalogUiState(
                    tracks = PreviewCurriculum.tracks,
                    selectedTrackId = "kotlin-for-android",
                    list = CatalogListState.Content(PreviewCurriculum.lessons),
                ),
                onAction = {},
                onLessonClick = {},
                selectedLessonId = "compose-state-hoisting",
                onOpenSettings = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CatalogScreenEmptyPreview() {
    PreviewTheme {
        Surface {
            CatalogScreen(
                state = CatalogUiState(
                    query = "bluetooth",
                    tracks = PreviewCurriculum.tracks,
                    list = CatalogListState.Empty,
                ),
                onAction = {},
                onLessonClick = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CatalogScreenErrorPreview() {
    PreviewTheme {
        Surface {
            CatalogScreen(
                state = CatalogUiState(list = CatalogListState.Error(DataError.Network)),
                onAction = {},
                onLessonClick = {},
            )
        }
    }
}
