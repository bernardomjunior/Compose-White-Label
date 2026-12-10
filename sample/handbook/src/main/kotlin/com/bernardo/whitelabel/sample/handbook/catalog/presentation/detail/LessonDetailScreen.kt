package com.bernardo.whitelabel.sample.handbook.catalog.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.bernardo.whitelabel.core.ui.components.AppTopBarLayout
import com.bernardo.whitelabel.core.ui.components.ErrorState
import com.bernardo.whitelabel.core.ui.components.LoadingState
import com.bernardo.whitelabel.core.ui.layout.AppLazyColumn
import com.bernardo.whitelabel.core.ui.layout.contentMaxWidth
import com.bernardo.whitelabel.core.ui.theme.PreviewTheme
import com.bernardo.whitelabel.sample.handbook.catalog.domain.LessonModel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.LessonSectionModel
import com.bernardo.whitelabel.sample.handbook.catalog.presentation.DifficultyBadge
import com.bernardo.whitelabel.sample.handbook.catalog.presentation.PreviewCurriculum
import com.bernardo.whitelabel.sample.handbook.catalog.presentation.label
import com.bernardo.whitelabel.sample.handbook.common.domain.DataError
import com.bernardo.whitelabel.sample.handbook.common.presentation.components.BackNavigationIcon
import com.bernardo.whitelabel.sample.handbook.common.presentation.components.CodeBlockCard
import com.bernardo.whitelabel.sample.handbook.common.presentation.heading
import com.bernardo.whitelabel.sample.handbook.common.presentation.message
import com.bernardo.whitelabel.sample.handbook.generated.resources.Res
import com.bernardo.whitelabel.sample.handbook.generated.resources.action_open_link
import com.bernardo.whitelabel.sample.handbook.generated.resources.action_retry
import com.bernardo.whitelabel.sample.handbook.generated.resources.error_title
import com.bernardo.whitelabel.sample.handbook.generated.resources.ic_open_in_new
import com.bernardo.whitelabel.sample.handbook.generated.resources.ic_tip
import com.bernardo.whitelabel.sample.handbook.generated.resources.ic_warning
import com.bernardo.whitelabel.sample.handbook.generated.resources.lesson_code_copied
import com.bernardo.whitelabel.sample.handbook.generated.resources.lesson_reference_label
import com.bernardo.whitelabel.sample.handbook.generated.resources.lesson_subtitle
import com.bernardo.whitelabel.sample.handbook.generated.resources.lesson_tip_label
import com.bernardo.whitelabel.sample.handbook.generated.resources.lesson_warning_label
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Structured lesson reader screen. Stateless apart from the snackbar: state in, actions out.
 *
 * @param onBack shown as a back button when non-null (compact single-pane navigation).
 */
@Composable
fun LessonDetailScreen(
    state: LessonDetailUiState,
    onAction: (LessonDetailAction) -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    val content = state as? LessonDetailUiState.Content

    AppTopBarLayout(
        title = content?.lesson?.title.orEmpty(),
        subtitle = content?.lesson?.let { lesson ->
            stringResource(
                Res.string.lesson_subtitle,
                lesson.trackTitle,
                lesson.difficulty.label(),
                lesson.estimatedMinutes,
            )
        },
        navigationIcon = { BackNavigationIcon(onBack) },
        modifier = modifier,
    ) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (state) {
                LessonDetailUiState.Loading -> LoadingState()

                is LessonDetailUiState.Error -> ErrorState(
                    title = stringResource(Res.string.error_title),
                    message = state.error.message(),
                    retryLabel = stringResource(Res.string.action_retry),
                    onRetry = { onAction(LessonDetailAction.Retry) },
                )

                is LessonDetailUiState.Content -> LessonBody(
                    lesson = state.lesson,
                    onCodeCopy = {
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(getString(Res.string.lesson_code_copied))
                        }
                    },
                    onOpenUrl = { url -> uriHandler.openUri(url) },
                )
            }
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
            )
        }
    }
}

@Composable
private fun LessonBody(
    lesson: LessonModel,
    onCodeCopy: () -> Unit,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sectionModifier = Modifier.contentMaxWidth().fillMaxWidth().padding(horizontal = 16.dp)
    AppLazyColumn(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "header") {
            LessonHeader(lesson = lesson, modifier = sectionModifier)
        }
        itemsIndexed(
            items = lesson.sections,
            key = { index, _ -> "section-$index" },
        ) { _, section ->
            LessonSectionItem(
                section = section,
                onCodeCopy = onCodeCopy,
                onOpenUrl = onOpenUrl,
                modifier = sectionModifier,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LessonHeader(lesson: LessonModel, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = lesson.summary,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            DifficultyBadge(
                difficulty = lesson.difficulty,
                modifier = Modifier.align(Alignment.CenterVertically),
            )
            lesson.tags.forEach { tag ->
                AssistChip(
                    onClick = {},
                    enabled = false,
                    label = { Text(text = "#$tag", style = MaterialTheme.typography.labelSmall) },
                )
            }
        }
    }
}

@Composable
private fun LessonSectionItem(
    section: LessonSectionModel,
    onCodeCopy: () -> Unit,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (section) {
        is LessonSectionModel.Prose -> ProseSection(section = section, modifier = modifier)

        is LessonSectionModel.Tip -> CalloutCard(
            badgeLabel = stringResource(Res.string.lesson_tip_label),
            title = section.title,
            body = section.body,
            icon = Res.drawable.ic_tip,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = modifier,
        )

        is LessonSectionModel.Warning -> CalloutCard(
            badgeLabel = stringResource(Res.string.lesson_warning_label),
            title = section.title,
            body = section.body,
            icon = Res.drawable.ic_warning,
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
            modifier = modifier,
        )

        is LessonSectionModel.Code -> CodeBlockCard(
            code = section.code,
            language = section.language,
            caption = section.caption,
            onCopy = onCodeCopy,
            modifier = modifier,
        )

        is LessonSectionModel.Reference -> ReferenceCard(
            section = section,
            onOpenUrl = onOpenUrl,
            modifier = modifier,
        )
    }
}

@Composable
private fun ProseSection(section: LessonSectionModel.Prose, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (section.heading != null) {
            Text(
                text = section.heading,
                style = MaterialTheme.typography.titleLargeEmphasized,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.heading(),
            )
        }
        Text(
            text = section.body,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun CalloutCard(
    badgeLabel: String,
    title: String,
    body: String,
    icon: DrawableResource,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = containerColor, contentColor = contentColor),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Text(text = badgeLabel, style = MaterialTheme.typography.labelLarge)
            }
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(text = body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun ReferenceCard(
    section: LessonSectionModel.Reference,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(
        onClick = { onOpenUrl(section.url) },
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(Res.string.lesson_reference_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(text = section.title, style = MaterialTheme.typography.titleSmall)
                if (section.description != null) {
                    Text(
                        text = section.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Icon(
                painter = painterResource(Res.drawable.ic_open_in_new),
                contentDescription = stringResource(Res.string.action_open_link),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun LessonDetailScreenLoadingPreview() {
    PreviewTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            LessonDetailScreen(state = LessonDetailUiState.Loading, onAction = {}, onBack = {})
        }
    }
}

@PreviewLightDark
@Composable
private fun LessonDetailScreenContentPreview() {
    PreviewTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            LessonDetailScreen(
                state = LessonDetailUiState.Content(PreviewCurriculum.lessonDetail),
                onAction = {},
                onBack = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun LessonDetailScreenErrorPreview() {
    PreviewTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            LessonDetailScreen(
                state = LessonDetailUiState.Error(DataError.NotFound),
                onAction = {},
                onBack = {},
            )
        }
    }
}
