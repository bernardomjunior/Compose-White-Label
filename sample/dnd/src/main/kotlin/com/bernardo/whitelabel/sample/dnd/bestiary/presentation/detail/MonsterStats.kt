package com.bernardo.whitelabel.sample.dnd.bestiary.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterModel
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.formatChallengeRating
import com.bernardo.whitelabel.sample.dnd.common.domain.abilityModifier
import com.bernardo.whitelabel.sample.dnd.common.presentation.components.StatCard
import com.bernardo.whitelabel.sample.dnd.common.presentation.formatModifier
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.ability_charisma
import com.bernardo.whitelabel.sample.dnd.generated.resources.ability_constitution
import com.bernardo.whitelabel.sample.dnd.generated.resources.ability_dexterity
import com.bernardo.whitelabel.sample.dnd.generated.resources.ability_intelligence
import com.bernardo.whitelabel.sample.dnd.generated.resources.ability_strength
import com.bernardo.whitelabel.sample.dnd.generated.resources.ability_wisdom
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_armor_class
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_challenge
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_challenge_value
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_hit_points
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_hit_points_value
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_languages
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_none
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_senses
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_speed
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_unknown
import org.jetbrains.compose.resources.stringResource

/** Armor class, hit points, speeds and challenge of a monster, as cards. */
@Composable
internal fun CoreStats(monster: MonsterModel, modifier: Modifier = Modifier) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StatCard(
            label = stringResource(Res.string.monster_armor_class),
            value = monster.armorClass?.toString() ?: stringResource(Res.string.monster_unknown),
        )
        StatCard(
            label = stringResource(Res.string.monster_hit_points),
            value = stringResource(Res.string.monster_hit_points_value, monster.hitPoints, monster.hitDice),
        )
        StatCard(
            label = stringResource(Res.string.monster_speed),
            value = monster.speeds.joinToString { (mode, value) -> "${mode.readable()} $value" }
                .ifEmpty { stringResource(Res.string.monster_unknown) },
        )
        StatCard(
            label = stringResource(Res.string.monster_challenge),
            value = stringResource(
                Res.string.monster_challenge_value,
                formatChallengeRating(monster.challengeRating),
                monster.xp,
            ),
        )
    }
}

/** The six ability scores of a monster, side by side. */
@Composable
internal fun AbilityScoresRow(monster: MonsterModel, modifier: Modifier = Modifier) {
    val labels = listOf(
        Res.string.ability_strength,
        Res.string.ability_dexterity,
        Res.string.ability_constitution,
        Res.string.ability_intelligence,
        Res.string.ability_wisdom,
        Res.string.ability_charisma,
    )
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        labels.zip(monster.abilityScores.all).forEach { (label, score) ->
            AbilityCell(
                label = stringResource(label),
                score = score,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun AbilityCell(label: String, score: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = formatModifier(abilityModifier(score)),
                style = MaterialTheme.typography.titleLargeEmphasized,
            )
            Text(text = score.toString(), style = MaterialTheme.typography.bodySmall)
        }
    }
}

/** Senses and languages of a monster. */
@Composable
internal fun Details(monster: MonsterModel, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        DetailLine(
            label = stringResource(Res.string.monster_senses),
            value = monster.senses.joinToString { (sense, value) -> "${sense.readable()} $value" }
                .ifEmpty { stringResource(Res.string.monster_none) },
        )
        DetailLine(
            label = stringResource(Res.string.monster_languages),
            value = monster.languages.ifBlank { stringResource(Res.string.monster_none) },
        )
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}

/** API keys such as `passive_perception` as readable text: `passive perception`. */
private fun String.readable(): String = replace(oldChar = '_', newChar = ' ')
