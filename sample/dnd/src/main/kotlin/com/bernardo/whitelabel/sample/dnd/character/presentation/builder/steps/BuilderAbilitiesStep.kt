package com.bernardo.whitelabel.sample.dnd.character.presentation.builder.steps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bernardo.whitelabel.core.ui.components.AppDropdownMenu
import com.bernardo.whitelabel.core.ui.layout.AppScrollColumn
import com.bernardo.whitelabel.core.ui.layout.contentMaxWidth
import com.bernardo.whitelabel.sample.dnd.character.domain.AbilityScoreRules
import com.bernardo.whitelabel.sample.dnd.character.domain.ScoreMethod
import com.bernardo.whitelabel.sample.dnd.character.presentation.builder.CharacterBuilderAction
import com.bernardo.whitelabel.sample.dnd.character.presentation.builder.CharacterBuilderUiState
import com.bernardo.whitelabel.sample.dnd.character.presentation.builder.valueOrNull
import com.bernardo.whitelabel.sample.dnd.character.presentation.label
import com.bernardo.whitelabel.sample.dnd.common.domain.Ability
import com.bernardo.whitelabel.sample.dnd.common.domain.abilityModifier
import com.bernardo.whitelabel.sample.dnd.common.presentation.formatModifier
import com.bernardo.whitelabel.sample.dnd.common.presentation.shortLabel
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_choose_value
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_lower
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_method_help_manual
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_method_help_point_buy
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_method_help_standard
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_points_left
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_racial_bonus
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_raise
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_total
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_add
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_arrow_drop_down
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_remove
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Centered, width-capped, scrolling column for the form steps. */
@Composable
internal fun FormColumn(content: @Composable () -> Unit) {
    AppScrollColumn(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.contentMaxWidth().fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) { content() }
    }
}

@Composable
internal fun AbilitiesStep(state: CharacterBuilderUiState, onAction: (CharacterBuilderAction) -> Unit) {
    val bonuses = state.race.valueOrNull()?.abilityBonuses.orEmpty()
    FormColumn {
        val methods = ScoreMethod.entries
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            methods.forEachIndexed { position, method ->
                SegmentedButton(
                    selected = method == state.method,
                    onClick = { onAction(CharacterBuilderAction.MethodSelected(method)) },
                    shape = SegmentedButtonDefaults.itemShape(index = position, count = methods.size),
                ) { Text(method.label()) }
            }
        }
        Text(
            text = stringResource(
                when (state.method) {
                    ScoreMethod.StandardArray -> Res.string.builder_method_help_standard
                    ScoreMethod.PointBuy -> Res.string.builder_method_help_point_buy
                    ScoreMethod.Manual -> Res.string.builder_method_help_manual
                },
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        state.pointsLeft?.let { left ->
            Text(
                text = stringResource(Res.string.builder_points_left, left, AbilityScoreRules.POINT_BUY_BUDGET),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Ability.entries.forEach { ability ->
            AbilityRow(
                ability = ability,
                state = state,
                bonus = bonuses[ability] ?: 0,
                onAction = onAction,
            )
        }
    }
}

@Composable
private fun AbilityRow(
    ability: Ability,
    state: CharacterBuilderUiState,
    bonus: Int,
    onAction: (CharacterBuilderAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val base = state.scores[ability] ?: 0
    val label = ability.shortLabel()
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(text = label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.width(56.dp))
        if (state.method == ScoreMethod.StandardArray) {
            StandardValuePicker(
                ability = ability,
                label = label,
                scores = state.scores,
                onAction = onAction,
            )
        } else {
            FilledTonalIconButton(
                onClick = { onAction(CharacterBuilderAction.ScoreChanged(ability = ability, delta = -1)) },
                enabled = AbilityScoreRules.canLower(
                    method = state.method,
                    scores = state.scores,
                    ability = ability,
                ),
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_remove),
                    contentDescription = stringResource(Res.string.builder_lower, label),
                )
            }
            Text(
                text = base.toString(),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.widthIn(min = 40.dp).padding(horizontal = 8.dp),
            )
            FilledTonalIconButton(
                onClick = { onAction(CharacterBuilderAction.ScoreChanged(ability = ability, delta = +1)) },
                enabled = AbilityScoreRules.canRaise(
                    method = state.method,
                    scores = state.scores,
                    ability = ability,
                ),
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_add),
                    contentDescription = stringResource(Res.string.builder_raise, label),
                )
            }
        }
        Spacer(Modifier.weight(1f))
        Column(horizontalAlignment = Alignment.End) {
            val total = base + bonus
            Text(
                text = stringResource(Res.string.builder_total, total, formatModifier(abilityModifier(total))),
                style = MaterialTheme.typography.titleMediumEmphasized,
            )
            if (bonus != 0) {
                Text(
                    text = stringResource(Res.string.builder_racial_bonus, formatModifier(bonus)),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Standard array: a button with the current value; its menu lists every value and who holds it. */
@Composable
private fun StandardValuePicker(
    ability: Ability,
    label: String,
    scores: Map<Ability, Int>,
    onAction: (CharacterBuilderAction) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text(text = (scores[ability] ?: 0).toString(), style = MaterialTheme.typography.titleMedium)
            Icon(
                painter = painterResource(Res.drawable.ic_arrow_drop_down),
                contentDescription = stringResource(Res.string.builder_choose_value, label),
            )
        }
        AppDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            AbilityScoreRules.standardArray.forEach { value ->
                val holder = scores.entries.firstOrNull { it.value == value }?.key
                DropdownMenuItem(
                    text = { Text(if (holder == null) "$value" else "$value · ${holder.shortLabel()}") },
                    onClick = {
                        expanded = false
                        onAction(CharacterBuilderAction.ScoreAssigned(ability = ability, value = value))
                    },
                )
            }
        }
    }
}
