package com.bernardo.whitelabel.sample.dnd.tracker.presentation

import androidx.compose.runtime.Composable
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_blinded
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_charmed
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_deafened
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_exhaustion
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_frightened
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_grappled
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_incapacitated
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_invisible
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_paralyzed
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_petrified
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_poisoned
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_prone
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_restrained
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_stunned
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_unconscious
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatCondition
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** The name of every condition. `TrackerLabelsTest` checks that no condition is missing. */
internal val conditionLabels: Map<CombatCondition, StringResource> = mapOf(
    CombatCondition.Blinded to Res.string.condition_blinded,
    CombatCondition.Charmed to Res.string.condition_charmed,
    CombatCondition.Deafened to Res.string.condition_deafened,
    CombatCondition.Exhaustion to Res.string.condition_exhaustion,
    CombatCondition.Frightened to Res.string.condition_frightened,
    CombatCondition.Grappled to Res.string.condition_grappled,
    CombatCondition.Incapacitated to Res.string.condition_incapacitated,
    CombatCondition.Invisible to Res.string.condition_invisible,
    CombatCondition.Paralyzed to Res.string.condition_paralyzed,
    CombatCondition.Petrified to Res.string.condition_petrified,
    CombatCondition.Poisoned to Res.string.condition_poisoned,
    CombatCondition.Prone to Res.string.condition_prone,
    CombatCondition.Restrained to Res.string.condition_restrained,
    CombatCondition.Stunned to Res.string.condition_stunned,
    CombatCondition.Unconscious to Res.string.condition_unconscious,
)

/** The localized name of a condition. */
@Composable
internal fun CombatCondition.label(): String = stringResource(conditionLabels.getValue(this))
