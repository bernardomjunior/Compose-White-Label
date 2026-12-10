package com.bernardo.whitelabel.sample.handbook.catalog.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.bernardo.whitelabel.core.ui.adaptive.ListDetailLayout
import com.bernardo.whitelabel.core.ui.components.EmptyState
import com.bernardo.whitelabel.sample.handbook.catalog.presentation.detail.LessonDetailScreen
import com.bernardo.whitelabel.sample.handbook.catalog.presentation.detail.LessonDetailViewModel
import com.bernardo.whitelabel.sample.handbook.catalog.presentation.list.CatalogScreen
import com.bernardo.whitelabel.sample.handbook.catalog.presentation.list.CatalogViewModel
import com.bernardo.whitelabel.sample.handbook.generated.resources.Res
import com.bernardo.whitelabel.sample.handbook.generated.resources.catalog_select_message
import com.bernardo.whitelabel.sample.handbook.generated.resources.catalog_select_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * The Learn destination: curriculum catalog and lesson reader in an adaptive list-detail layout.
 *
 * @param onOpenSettings shows a settings button in the catalog top bar when non-null.
 */
@Composable
fun CatalogRoute(modifier: Modifier = Modifier, onOpenSettings: (() -> Unit)? = null) {
    ListDetailLayout(
        modifier = modifier,
        list = { selectedKey, onSelect ->
            val viewModel = koinViewModel<CatalogViewModel>()
            val state by viewModel.state.collectAsState()
            CatalogScreen(
                state = state,
                onAction = viewModel::onAction,
                onLessonClick = onSelect,
                selectedLessonId = selectedKey,
                onOpenSettings = onOpenSettings,
            )
        },
        detail = { lessonId, onBack, _ ->
            LessonDetailRoute(lessonId = lessonId, onBack = onBack)
        },
        emptyDetail = {
            EmptyState(
                title = stringResource(Res.string.catalog_select_title),
                message = stringResource(Res.string.catalog_select_message),
            )
        },
    )
}

/** Reader for one lesson with its own ViewModel scoped to [lessonId]. */
@Composable
fun LessonDetailRoute(lessonId: String, onBack: (() -> Unit)?, modifier: Modifier = Modifier) {
    val viewModel = koinViewModel<LessonDetailViewModel>(key = "lesson-$lessonId") { parametersOf(lessonId) }
    val state by viewModel.state.collectAsState()
    LessonDetailScreen(state = state, onAction = viewModel::onAction, onBack = onBack, modifier = modifier)
}
