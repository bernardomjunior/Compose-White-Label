package com.bernardo.whitelabel.sample.dnd.character.presentation.builder.steps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bernardo.whitelabel.core.ui.components.ErrorState
import com.bernardo.whitelabel.core.ui.components.LoadingState
import com.bernardo.whitelabel.core.ui.components.pageListItemColors
import com.bernardo.whitelabel.core.ui.layout.AppLazyColumn
import com.bernardo.whitelabel.sample.dnd.character.domain.BackgroundOptionModel
import com.bernardo.whitelabel.sample.dnd.character.domain.ClassOptionModel
import com.bernardo.whitelabel.sample.dnd.character.domain.RaceOptionModel
import com.bernardo.whitelabel.sample.dnd.character.domain.Skill
import com.bernardo.whitelabel.sample.dnd.character.presentation.builder.OptionList
import com.bernardo.whitelabel.sample.dnd.character.presentation.builder.Picked
import com.bernardo.whitelabel.sample.dnd.character.presentation.label
import com.bernardo.whitelabel.sample.dnd.common.domain.Ability
import com.bernardo.whitelabel.sample.dnd.common.presentation.formatModifier
import com.bernardo.whitelabel.sample.dnd.common.presentation.message
import com.bernardo.whitelabel.sample.dnd.common.presentation.shortLabel
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.action_retry
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_background_info
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_class_info
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_loading_details
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_no_bonuses
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_race_info
import com.bernardo.whitelabel.sample.dnd.generated.resources.error_title
import org.jetbrains.compose.resources.stringResource

/**
 * A list to pick one option from. Every row shows its details once they load; if they failed, the
 * picked row offers a retry (the others stay quiet so an offline list is not full of errors).
 */
@Composable
internal fun <T> OptionStep(
    list: OptionList,
    details: Map<String, Picked<T>>,
    selectedIndex: String?,
    onPick: (String) -> Unit,
    onRetry: () -> Unit,
    info: @Composable (T) -> String,
    modifier: Modifier = Modifier,
) {
    when (list) {
        OptionList.Loading -> LoadingState(modifier)

        is OptionList.Failed -> ErrorState(
            title = stringResource(Res.string.error_title),
            message = list.error.message(),
            retryLabel = stringResource(Res.string.action_retry),
            onRetry = onRetry,
            modifier = modifier,
        )

        is OptionList.Ready -> AppLazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items(items = list.options, key = { it.index }) { option ->
                val selected = option.index == selectedIndex
                val optionDetails = details[option.index] ?: Picked.Loading(option.index)
                val showDetails = optionDetails !is Picked.Failed || selected
                ListItem(
                    colors = pageListItemColors(),
                    selected = selected,
                    onClick = { onPick(option.index) },
                    modifier = Modifier.fillMaxWidth(),
                    supportingContent = if (showDetails) {
                        { PickedDetails(picked = optionDetails, onRetry = onRetry, info = info) }
                    } else {
                        null
                    },
                ) {
                    Text(text = option.name, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun <T> PickedDetails(picked: Picked<T>, onRetry: () -> Unit, info: @Composable (T) -> String) {
    when (picked) {
        Picked.None -> Unit

        is Picked.Loading -> Text(stringResource(Res.string.builder_loading_details))

        is Picked.Ready -> Text(info(picked.value))

        is Picked.Failed -> Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = picked.error.message(),
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.error,
            )
            TextButton(onClick = onRetry) { Text(stringResource(Res.string.action_retry)) }
        }
    }
}

@Composable
internal fun raceInfo(race: RaceOptionModel): String {
    val bonuses = Ability.entries.mapNotNull { ability ->
        race.abilityBonuses[ability]?.let { "${ability.shortLabel()} ${formatModifier(it)}" }
    }
    val bonusText = if (bonuses.isEmpty()) stringResource(Res.string.builder_no_bonuses) else bonuses.joinToString(", ")
    return stringResource(Res.string.builder_race_info, race.speed, bonusText)
}

@Composable
internal fun classInfo(characterClass: ClassOptionModel): String {
    val saves = Ability.entries.filter { it in characterClass.savingThrows }.map { it.shortLabel() }
    return stringResource(Res.string.builder_class_info, characterClass.hitDie, saves.joinToString(", "))
}

@Composable
internal fun backgroundInfo(background: BackgroundOptionModel): String {
    val skills = Skill.entries.filter { it in background.skills }.map { it.label() }
    return stringResource(Res.string.builder_background_info, skills.joinToString(", "))
}
