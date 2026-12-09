package com.bernardo.whitelabel.sample.dnd.encounter.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.bernardo.whitelabel.core.ui.components.AppTopBarLayout
import com.bernardo.whitelabel.core.ui.components.pageListItemColors
import com.bernardo.whitelabel.core.ui.layout.AppLazyColumn
import com.bernardo.whitelabel.core.ui.theme.PreviewTheme
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.formatChallengeRating
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.common.presentation.components.BackNavigationIcon
import com.bernardo.whitelabel.sample.dnd.common.presentation.components.StatCard
import com.bernardo.whitelabel.sample.dnd.common.presentation.heading
import com.bernardo.whitelabel.sample.dnd.common.presentation.message
import com.bernardo.whitelabel.sample.dnd.encounter.domain.Difficulty
import com.bernardo.whitelabel.sample.dnd.encounter.domain.EncounterAssessmentModel
import com.bernardo.whitelabel.sample.dnd.encounter.domain.EncounterEntryModel
import com.bernardo.whitelabel.sample.dnd.encounter.domain.EncounterRules
import com.bernardo.whitelabel.sample.dnd.encounter.domain.PartyModel
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_add_monster
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_adjusted_xp
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_clear
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_decrease
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_difficulty
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_difficulty_deadly
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_difficulty_easy
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_difficulty_empty
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_difficulty_hard
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_difficulty_medium
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_difficulty_trivial
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_dismiss
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_empty
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_increase
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_loading_monster
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_monster_info
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_monsters
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_multiplier
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_multiplier_value
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_open_tracker
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_party
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_party_level
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_party_size
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_remove
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_start_combat
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_threshold_deadly
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_threshold_easy
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_threshold_hard
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_threshold_medium
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_thresholds
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_title
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_total_xp
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_xp_each
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_add
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_delete
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_remove
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * The encounter builder: party size and level, the monsters, and how hard the fight is for that
 * party. Stateless: state in, actions out.
 *
 * @param onAddMonster opens the monster picker.
 * @param onBack closes the builder; the arrow is hidden when null.
 */
@Composable
fun EncounterScreen(
    state: EncounterUiState,
    onAction: (EncounterAction) -> Unit,
    onAddMonster: () -> Unit,
    onStartCombat: () -> Unit,
    onOpenTracker: () -> Unit,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    AppTopBarLayout(
        title = stringResource(Res.string.encounter_title),
        navigationIcon = { BackNavigationIcon(onBack) },
        actions = {
            if (state.entries.isNotEmpty()) {
                IconButton(onClick = { onAction(EncounterAction.Clear) }) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_delete),
                        contentDescription = stringResource(Res.string.encounter_clear),
                    )
                }
            }
        },
        modifier = modifier,
    ) {
        AppLazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { PartyCard(party = state.party, onAction = onAction) }
            item { AssessmentCard(state.assessment) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = onStartCombat,
                        enabled = state.entries.isNotEmpty(),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(Res.string.encounter_start_combat))
                    }
                    OutlinedButton(onClick = onOpenTracker) { Text(stringResource(Res.string.encounter_open_tracker)) }
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(Res.string.encounter_monsters),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f).heading(),
                    )
                    Button(onClick = onAddMonster) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_add),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(Res.string.encounter_add_monster),
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                }
            }
            state.error?.let { error ->
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = error.message(),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = { onAction(EncounterAction.DismissError) }) {
                            Text(stringResource(Res.string.encounter_dismiss))
                        }
                    }
                }
            }
            if (state.entries.isEmpty() && state.loading.isEmpty()) {
                item {
                    Text(
                        text = stringResource(Res.string.encounter_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(items = state.entries, key = { it.index }) { entry ->
                EntryRow(entry = entry, onAction = onAction)
            }
            items(state.loading) { name ->
                ListItem(
                    colors = pageListItemColors(),
                    leadingContent = { CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp) },
                ) { Text(stringResource(Res.string.encounter_loading_monster, name)) }
            }
        }
    }
}

@Composable
private fun PartyCard(party: PartyModel, onAction: (EncounterAction) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(Res.string.encounter_party),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.heading(),
            )
            val sizeLabel = stringResource(Res.string.encounter_party_size)
            Stepper(
                label = sizeLabel,
                value = party.size,
                canDecrease = party.size > EncounterRules.MIN_PARTY_SIZE,
                canIncrease = party.size < EncounterRules.MAX_PARTY_SIZE,
                onChange = { onAction(EncounterAction.SetPartySize(party.size + it)) },
            )
            val levelLabel = stringResource(Res.string.encounter_party_level)
            Stepper(
                label = levelLabel,
                value = party.level,
                canDecrease = party.level > EncounterRules.MIN_LEVEL,
                canIncrease = party.level < EncounterRules.MAX_LEVEL,
                onChange = { onAction(EncounterAction.SetPartyLevel(party.level + it)) },
            )
        }
    }
}

@Composable
private fun AssessmentCard(assessment: EncounterAssessmentModel) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (assessment.difficulty) {
        Difficulty.Trivial, Difficulty.Easy -> colors.secondaryContainer to colors.onSecondaryContainer
        Difficulty.Medium -> colors.tertiaryContainer to colors.onTertiaryContainer
        Difficulty.Hard, Difficulty.Deadly -> colors.errorContainer to colors.onErrorContainer
    }
    val isEmpty = assessment.monsterCount == 0
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = stringResource(Res.string.encounter_difficulty),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.heading(),
            )
            Surface(
                shape = MaterialTheme.shapes.large,
                color = if (isEmpty) colors.surfaceContainerHighest else container,
                contentColor = if (isEmpty) colors.onSurfaceVariant else content,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (isEmpty) {
                        Text(
                            text = stringResource(Res.string.encounter_difficulty_empty),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    } else {
                        Text(
                            text = assessment.difficulty.label(),
                            style = MaterialTheme.typography.headlineMediumEmphasized,
                        )
                        Text(
                            text = stringResource(Res.string.encounter_adjusted_xp, assessment.adjustedXp),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard(
                    label = stringResource(Res.string.encounter_total_xp),
                    value = assessment.totalXp.toString(),
                    modifier = Modifier.weight(1f),
                )
                StatCard(
                    label = stringResource(Res.string.encounter_multiplier),
                    value = stringResource(
                        Res.string.encounter_multiplier_value,
                        formatMultiplier(assessment.multiplier),
                    ),
                    modifier = Modifier.weight(1f),
                )
                StatCard(
                    label = stringResource(Res.string.encounter_xp_each),
                    value = assessment.xpPerCharacter.toString(),
                    modifier = Modifier.weight(1f),
                )
            }
            Text(
                text = stringResource(Res.string.encounter_thresholds),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val thresholds = assessment.thresholds
            Text(
                text = listOf(
                    stringResource(Res.string.encounter_threshold_easy, thresholds.easy),
                    stringResource(Res.string.encounter_threshold_medium, thresholds.medium),
                    stringResource(Res.string.encounter_threshold_hard, thresholds.hard),
                    stringResource(Res.string.encounter_threshold_deadly, thresholds.deadly),
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun EntryRow(entry: EncounterEntryModel, onAction: (EncounterAction) -> Unit) {
    ListItem(
        colors = pageListItemColors(),
        supportingContent = {
            Text(
                text = stringResource(
                    Res.string.encounter_monster_info,
                    formatChallengeRating(entry.challengeRating),
                    entry.xp,
                ),
            )
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onAction(EncounterAction.ChangeCount(index = entry.index, delta = -1)) }) {
                    Icon(
                        painter = painterResource(
                            if (entry.count > 1) Res.drawable.ic_remove else Res.drawable.ic_delete,
                        ),
                        contentDescription = stringResource(
                            if (entry.count > 1) Res.string.encounter_decrease else Res.string.encounter_remove,
                            entry.name,
                        ),
                    )
                }
                Text(text = "${entry.count}", style = MaterialTheme.typography.titleMedium)
                IconButton(
                    onClick = { onAction(EncounterAction.ChangeCount(index = entry.index, delta = +1)) },
                    enabled = entry.count < MAX_COPIES,
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_add),
                        contentDescription = stringResource(Res.string.encounter_increase, entry.name),
                    )
                }
            }
        },
        modifier = Modifier.fillMaxWidth(),
    ) { Text(text = entry.name, style = MaterialTheme.typography.titleMedium) }
}

/** A label, a value and minus and plus buttons. */
@Composable
private fun Stepper(label: String, value: Int, canDecrease: Boolean, canIncrease: Boolean, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        IconButton(onClick = { onChange(-1) }, enabled = canDecrease) {
            Icon(
                painter = painterResource(Res.drawable.ic_remove),
                contentDescription = stringResource(Res.string.encounter_decrease, label),
            )
        }
        Text(
            text = "$value",
            style = MaterialTheme.typography.titleMediumEmphasized,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
        IconButton(onClick = { onChange(+1) }, enabled = canIncrease) {
            Icon(
                painter = painterResource(Res.drawable.ic_add),
                contentDescription = stringResource(Res.string.encounter_increase, label),
            )
        }
    }
}

@Composable
internal fun Difficulty.label(): String = stringResource(
    when (this) {
        Difficulty.Trivial -> Res.string.encounter_difficulty_trivial
        Difficulty.Easy -> Res.string.encounter_difficulty_easy
        Difficulty.Medium -> Res.string.encounter_difficulty_medium
        Difficulty.Hard -> Res.string.encounter_difficulty_hard
        Difficulty.Deadly -> Res.string.encounter_difficulty_deadly
    },
)

/** 1.5 as `1.5`, 2.0 as `2`. */
internal fun formatMultiplier(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()

private val previewEntries = listOf(
    EncounterEntryModel(index = "goblin", name = "Goblin", challengeRating = 0.25, xp = 50, count = 4),
    EncounterEntryModel(index = "ogre", name = "Ogre", challengeRating = 2.0, xp = 450, count = 1),
)

@PreviewLightDark
@Composable
private fun EncounterScreenEmptyPreview() {
    PreviewTheme {
        Surface {
            EncounterScreen(
                state = EncounterUiState(),
                onAction = {},
                onAddMonster = {},
                onStartCombat = {},
                onOpenTracker = {},
                onBack = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun EncounterScreenContentPreview() {
    PreviewTheme {
        Surface {
            EncounterScreen(
                state = EncounterUiState(party = PartyModel(size = 4, level = 3), entries = previewEntries),
                onAction = {},
                onAddMonster = {},
                onStartCombat = {},
                onOpenTracker = {},
                onBack = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun EncounterScreenLoadingAndErrorPreview() {
    PreviewTheme {
        Surface {
            EncounterScreen(
                state = EncounterUiState(
                    party = PartyModel(size = 2, level = 1),
                    entries = previewEntries.take(1),
                    loading = listOf("Ogre"),
                    error = DataError.Network,
                ),
                onAction = {},
                onAddMonster = {},
                onStartCombat = {},
                onOpenTracker = {},
                onBack = null,
            )
        }
    }
}
