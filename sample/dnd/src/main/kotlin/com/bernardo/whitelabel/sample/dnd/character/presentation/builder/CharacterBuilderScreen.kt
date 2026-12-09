package com.bernardo.whitelabel.sample.dnd.character.presentation.builder

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.bernardo.whitelabel.core.ui.components.AppTopBarLayout
import com.bernardo.whitelabel.core.ui.layout.AppLazyRow
import com.bernardo.whitelabel.core.ui.theme.PreviewTheme
import com.bernardo.whitelabel.sample.dnd.character.domain.AbilityScoreRules
import com.bernardo.whitelabel.sample.dnd.character.domain.ScoreMethod
import com.bernardo.whitelabel.sample.dnd.character.domain.Skill
import com.bernardo.whitelabel.sample.dnd.character.presentation.PreviewCharacters
import com.bernardo.whitelabel.sample.dnd.character.presentation.builder.steps.AbilitiesStep
import com.bernardo.whitelabel.sample.dnd.character.presentation.builder.steps.OptionStep
import com.bernardo.whitelabel.sample.dnd.character.presentation.builder.steps.ReviewStep
import com.bernardo.whitelabel.sample.dnd.character.presentation.builder.steps.SkillsStep
import com.bernardo.whitelabel.sample.dnd.character.presentation.builder.steps.backgroundInfo
import com.bernardo.whitelabel.sample.dnd.character.presentation.builder.steps.classInfo
import com.bernardo.whitelabel.sample.dnd.character.presentation.builder.steps.raceInfo
import com.bernardo.whitelabel.sample.dnd.character.presentation.label
import com.bernardo.whitelabel.sample.dnd.common.domain.Ability
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.common.presentation.components.BackNavigationIcon
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_save
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_step
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_step_chip
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_step_chip_choice
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_step_done
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_title
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_check
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * The character builder: race, class, background, ability scores, skills, then a review with the
 * name and the finished sheet. Stateless: state in, actions out.
 *
 * @param onClose shown as a back button when non-null (builder shown alone on compact windows).
 */
@Composable
fun CharacterBuilderScreen(
    state: CharacterBuilderUiState,
    onAction: (CharacterBuilderAction) -> Unit,
    modifier: Modifier = Modifier,
    onClose: (() -> Unit)? = null,
) {
    val steps = BuilderStep.entries
    AppTopBarLayout(
        title = stringResource(Res.string.builder_title),
        subtitle = stringResource(Res.string.builder_step, state.step.ordinal + 1, steps.size, state.step.label()),
        navigationIcon = { BackNavigationIcon(onClose) },
        modifier = modifier,
    ) {
        StepList(state = state, onAction = onAction, modifier = Modifier.padding(vertical = 4.dp))
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val retry = { onAction(CharacterBuilderAction.Retry) }
            when (state.step) {
                BuilderStep.Race -> OptionStep(
                    list = state.races,
                    details = state.raceDetails,
                    selectedIndex = state.selectedRace,
                    onPick = { onAction(CharacterBuilderAction.RacePicked(it)) },
                    onRetry = retry,
                    info = { race -> raceInfo(race) },
                )

                BuilderStep.Class -> OptionStep(
                    list = state.classes,
                    details = state.classDetails,
                    selectedIndex = state.selectedClass,
                    onPick = { onAction(CharacterBuilderAction.ClassPicked(it)) },
                    onRetry = retry,
                    info = { characterClass -> classInfo(characterClass) },
                )

                BuilderStep.Background -> OptionStep(
                    list = state.backgrounds,
                    details = state.backgroundDetails,
                    selectedIndex = state.selectedBackground,
                    onPick = { onAction(CharacterBuilderAction.BackgroundPicked(it)) },
                    onRetry = retry,
                    info = { background -> backgroundInfo(background) },
                )

                BuilderStep.Abilities -> AbilitiesStep(state = state, onAction = onAction)

                BuilderStep.Skills -> SkillsStep(state = state, onAction = onAction)

                BuilderStep.Review -> ReviewStep(state = state, onAction = onAction)
            }
            if (state.step == BuilderStep.Review) {
                SaveButton(
                    enabled = state.canSave,
                    onClick = { onAction(CharacterBuilderAction.Save) },
                    modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
                )
            }
        }
    }
}

/**
 * The floating save button. A floating action button has no disabled state, so while the character
 * cannot be saved it is greyed out, marked as disabled for screen readers and ignores clicks.
 */
@Composable
private fun SaveButton(enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val contentColor = if (enabled) colors.onPrimaryContainer else colors.onSurface.copy(alpha = 0.38f)
    ExtendedFloatingActionButton(
        onClick = { if (enabled) onClick() },
        icon = { Icon(painter = painterResource(Res.drawable.ic_check), contentDescription = null) },
        text = { Text(stringResource(Res.string.builder_save)) },
        containerColor = if (enabled) colors.primaryContainer else colors.surfaceContainerHighest,
        contentColor = contentColor,
        modifier = modifier.semantics { if (!enabled) disabled() },
    )
}

/**
 * All the builder's steps as a row of chips, the current one selected. A chip is enabled once every
 * step before it is complete, and a completed choice shows in its chip ("2. Class: Wizard"). The row
 * scrolls itself so the current step is its first chip, when the row is long enough to allow it.
 */
@Composable
private fun StepList(
    state: CharacterBuilderUiState,
    onAction: (CharacterBuilderAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(state.step) {
        // Current step first in the row. Near the end the row cannot scroll that far, so the last
        // steps stay at the end (the list stops at its last item).
        listState.animateScrollToItem(state.step.ordinal)
    }
    AppLazyRow(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(items = BuilderStep.entries, key = { it.name }) { step ->
            val number = step.ordinal + 1
            val choice = when (step) {
                BuilderStep.Race -> state.race.valueOrNull()?.option?.name
                BuilderStep.Class -> state.characterClass.valueOrNull()?.option?.name
                BuilderStep.Background -> state.background.valueOrNull()?.option?.name
                else -> null
            }
            val complete = state.isComplete(step)
            FilterChip(
                selected = step == state.step,
                enabled = state.isReachable(step),
                onClick = { onAction(CharacterBuilderAction.StepSelected(step)) },
                label = {
                    Text(
                        if (choice == null) {
                            stringResource(Res.string.builder_step_chip, number, step.label())
                        } else {
                            stringResource(Res.string.builder_step_chip_choice, number, step.label(), choice)
                        },
                    )
                },
                leadingIcon = if (complete) {
                    {
                        Icon(
                            painter = painterResource(Res.drawable.ic_check),
                            contentDescription = stringResource(Res.string.builder_step_done),
                        )
                    }
                } else {
                    null
                },
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CharacterBuilderScreenLoadingPreview() {
    PreviewTheme { Surface { CharacterBuilderScreen(state = CharacterBuilderUiState(), onAction = {}, onClose = {}) } }
}

@PreviewLightDark
@Composable
private fun CharacterBuilderScreenRacePickedPreview() {
    PreviewTheme {
        Surface {
            CharacterBuilderScreen(
                state = CharacterBuilderUiState(
                    races = OptionList.Ready(PreviewCharacters.races),
                    raceDetails = PreviewCharacters.raceDetails,
                    selectedRace = "elf",
                ),
                onAction = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CharacterBuilderScreenErrorPreview() {
    PreviewTheme {
        Surface {
            CharacterBuilderScreen(
                state = CharacterBuilderUiState(
                    step = BuilderStep.Class,
                    classes = OptionList.Failed(DataError.Network),
                ),
                onAction = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CharacterBuilderScreenPointBuyPreview() {
    PreviewTheme {
        Surface {
            CharacterBuilderScreen(
                state = PreviewCharacters.completeBuilder.copy(
                    step = BuilderStep.Abilities,
                    method = ScoreMethod.PointBuy,
                    scores = AbilityScoreRules.initialScores(ScoreMethod.PointBuy) + (Ability.Intelligence to 15),
                ),
                onAction = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CharacterBuilderScreenSkillsPreview() {
    PreviewTheme {
        Surface {
            CharacterBuilderScreen(
                state = PreviewCharacters.completeBuilder.copy(step = BuilderStep.Skills, skills = setOf(Skill.Arcana)),
                onAction = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CharacterBuilderScreenReviewPreview() {
    PreviewTheme { Surface { CharacterBuilderScreen(state = PreviewCharacters.completeBuilder, onAction = {}) } }
}
