package com.bernardo.whitelabel.sample.dnd.character.presentation.builder.steps

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.bernardo.whitelabel.sample.dnd.character.domain.Skill
import com.bernardo.whitelabel.sample.dnd.character.domain.SkillRules
import com.bernardo.whitelabel.sample.dnd.character.presentation.builder.CharacterBuilderAction
import com.bernardo.whitelabel.sample.dnd.character.presentation.builder.CharacterBuilderUiState
import com.bernardo.whitelabel.sample.dnd.character.presentation.builder.valueOrNull
import com.bernardo.whitelabel.sample.dnd.character.presentation.label
import com.bernardo.whitelabel.sample.dnd.common.presentation.shortLabel
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_no_skills
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_skills_chosen
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_skills_from_background
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_skills_from_class
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SkillsStep(state: CharacterBuilderUiState, onAction: (CharacterBuilderAction) -> Unit) {
    val characterClass = state.characterClass.valueOrNull() ?: return
    val background = state.background.valueOrNull()
    val choosable = SkillRules.choosable(characterClass = characterClass, background = background)
    val required = state.skillsRequired
    FormColumn {
        if (background != null && background.skills.isNotEmpty()) {
            Text(
                text = stringResource(Res.string.builder_skills_from_background),
                style = MaterialTheme.typography.titleMedium,
            )
            Skill.entries.filter { it in background.skills }.forEach { skill ->
                SkillCheckRow(skill = skill, checked = true, enabled = false, onToggle = {})
            }
        }
        if (required == 0) {
            Text(text = stringResource(Res.string.builder_no_skills), style = MaterialTheme.typography.bodyMedium)
        } else {
            Text(
                text = pluralStringResource(Res.plurals.builder_skills_from_class, required, required),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(Res.string.builder_skills_chosen, state.skills.size, required),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            choosable.forEach { skill ->
                val checked = skill in state.skills
                SkillCheckRow(
                    skill = skill,
                    checked = checked,
                    enabled = checked || state.skills.size < required,
                    onToggle = { onAction(CharacterBuilderAction.SkillToggled(skill)) },
                )
            }
        }
    }
}

@Composable
private fun SkillCheckRow(skill: Skill, checked: Boolean, enabled: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, enabled = enabled, role = Role.Checkbox, onValueChange = { onToggle() }),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The row handles the click, so the box itself is not clickable (one target for screen readers).
        Checkbox(checked = checked, onCheckedChange = null, enabled = enabled)
        Text(
            text = "${skill.label()} (${skill.ability.shortLabel()})",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 12.dp),
        )
    }
}
