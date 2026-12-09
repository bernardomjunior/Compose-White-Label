package com.bernardo.whitelabel.sample.dnd.bestiary.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.bernardo.whitelabel.core.ui.components.AppTopBarLayout
import com.bernardo.whitelabel.core.ui.components.ErrorState
import com.bernardo.whitelabel.core.ui.components.LoadingState
import com.bernardo.whitelabel.core.ui.layout.AppLazyColumn
import com.bernardo.whitelabel.core.ui.layout.contentMaxWidth
import com.bernardo.whitelabel.core.ui.theme.PreviewTheme
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterModel
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterTraitModel
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.PreviewMonsters
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.common.presentation.components.BackNavigationIcon
import com.bernardo.whitelabel.sample.dnd.common.presentation.components.FavoriteToggle
import com.bernardo.whitelabel.sample.dnd.common.presentation.components.HeroImage
import com.bernardo.whitelabel.sample.dnd.common.presentation.heading
import com.bernardo.whitelabel.sample.dnd.common.presentation.message
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.action_retry
import com.bernardo.whitelabel.sample.dnd.generated.resources.error_title
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_actions
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_legendary_actions
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_reactions
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_subtitle
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_subtitle_with_subtype
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_traits
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * A monster's stat block. Stateless: state in, actions out.
 *
 * @param onBack shown as a back button when non-null (when the detail is shown alone on compact
 * windows; on wide windows the list stays visible and no back button is needed).
 */
@Composable
fun MonsterDetailScreen(
    state: MonsterDetailUiState,
    onAction: (MonsterDetailAction) -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
) {
    AppTopBarLayout(
        title = (state as? MonsterDetailUiState.Content)?.monster?.name.orEmpty(),
        subtitle = (state as? MonsterDetailUiState.Content)?.monster?.let { monsterSubtitle(it) },
        navigationIcon = { BackNavigationIcon(onBack) },
        actions = {
            if (state is MonsterDetailUiState.Content) {
                FavoriteToggle(
                    isFavorite = state.isFavorite,
                    onToggle = { onAction(MonsterDetailAction.ToggleFavorite) },
                )
            }
        },
        modifier = modifier,
    ) {
        Box(modifier = Modifier.weight(1f)) {
            when (state) {
                MonsterDetailUiState.Loading -> LoadingState()

                is MonsterDetailUiState.Error -> ErrorState(
                    title = stringResource(Res.string.error_title),
                    message = state.error.message(),
                    retryLabel = stringResource(Res.string.action_retry),
                    onRetry = { onAction(MonsterDetailAction.Retry) },
                )

                is MonsterDetailUiState.Content -> StatBlock(state.monster)
            }
        }
    }
}

@Composable
private fun monsterSubtitle(monster: MonsterModel): String = if (monster.subtype == null) {
    stringResource(Res.string.monster_subtitle, monster.size, monster.type, monster.alignment)
} else {
    stringResource(
        Res.string.monster_subtitle_with_subtype,
        monster.size,
        monster.type,
        monster.subtype,
        monster.alignment,
    )
}

@Composable
private fun StatBlock(monster: MonsterModel, modifier: Modifier = Modifier) {
    // Content is centered and capped in width so it stays readable in a wide desktop window.
    val section = Modifier.contentMaxWidth().fillMaxWidth().padding(horizontal = 16.dp)
    AppLazyColumn(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (monster.imageUrl != null) {
            item { HeroImage(imageUrl = monster.imageUrl, contentDescription = monster.name) }
        }
        item { CoreStats(monster = monster, modifier = section) }
        item { AbilityScoresRow(monster = monster, modifier = section) }
        item { Details(monster = monster, modifier = section) }
        traitSection(title = Res.string.monster_traits, traits = monster.specialAbilities, modifier = section)
        traitSection(title = Res.string.monster_actions, traits = monster.actions, modifier = section)
        traitSection(
            title = Res.string.monster_legendary_actions,
            traits = monster.legendaryActions,
            modifier = section,
        )
        traitSection(title = Res.string.monster_reactions, traits = monster.reactions, modifier = section)
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.traitSection(
    title: StringResource,
    traits: List<MonsterTraitModel>,
    modifier: Modifier,
) {
    if (traits.isEmpty()) return
    item(key = title.key) {
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.titleLargeEmphasized,
            color = MaterialTheme.colorScheme.primary,
            modifier = modifier.heading(),
        )
    }
    traits.forEachIndexed { position, trait ->
        item(key = "${title.key}-$position") {
            Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = trait.name, style = MaterialTheme.typography.titleSmall)
                Text(text = trait.description, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun MonsterDetailScreenLoadingPreview() {
    PreviewTheme {
        Surface { MonsterDetailScreen(state = MonsterDetailUiState.Loading, onAction = {}, onBack = {}) }
    }
}

@PreviewLightDark
@Composable
private fun MonsterDetailScreenContentPreview() {
    PreviewTheme {
        Surface {
            MonsterDetailScreen(
                state = MonsterDetailUiState.Content(PreviewMonsters.goblin),
                onAction = {},
                onBack = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun MonsterDetailScreenErrorPreview() {
    PreviewTheme {
        Surface {
            MonsterDetailScreen(
                state = MonsterDetailUiState.Error(DataError.NotFound),
                onAction = {},
                onBack = {},
            )
        }
    }
}
