package com.bernardo.whitelabel.sample.dnd.character.presentation

import androidx.compose.runtime.Composable
import com.bernardo.whitelabel.sample.dnd.character.domain.EquipmentItemModel
import com.bernardo.whitelabel.sample.dnd.character.domain.ScoreMethod
import com.bernardo.whitelabel.sample.dnd.character.domain.Skill
import com.bernardo.whitelabel.sample.dnd.character.presentation.builder.BuilderStep
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_method_manual
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_method_point_buy
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_method_standard
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_step_abilities
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_step_background
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_step_class
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_step_race
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_step_review
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_step_skills
import com.bernardo.whitelabel.sample.dnd.generated.resources.sheet_equipment_item
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_acrobatics
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_animal_handling
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_arcana
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_athletics
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_deception
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_history
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_insight
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_intimidation
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_investigation
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_medicine
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_nature
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_perception
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_performance
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_persuasion
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_religion
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_sleight_of_hand
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_stealth
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_survival
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** The name of every skill. `CharacterLabelsTest` checks that no skill is missing. */
internal val skillLabels: Map<Skill, StringResource> = mapOf(
    Skill.Acrobatics to Res.string.skill_acrobatics,
    Skill.AnimalHandling to Res.string.skill_animal_handling,
    Skill.Arcana to Res.string.skill_arcana,
    Skill.Athletics to Res.string.skill_athletics,
    Skill.Deception to Res.string.skill_deception,
    Skill.History to Res.string.skill_history,
    Skill.Insight to Res.string.skill_insight,
    Skill.Intimidation to Res.string.skill_intimidation,
    Skill.Investigation to Res.string.skill_investigation,
    Skill.Medicine to Res.string.skill_medicine,
    Skill.Nature to Res.string.skill_nature,
    Skill.Perception to Res.string.skill_perception,
    Skill.Performance to Res.string.skill_performance,
    Skill.Persuasion to Res.string.skill_persuasion,
    Skill.Religion to Res.string.skill_religion,
    Skill.SleightOfHand to Res.string.skill_sleight_of_hand,
    Skill.Stealth to Res.string.skill_stealth,
    Skill.Survival to Res.string.skill_survival,
)

@Composable
internal fun Skill.label(): String = stringResource(skillLabels.getValue(this))

@Composable
internal fun ScoreMethod.label(): String = stringResource(
    when (this) {
        ScoreMethod.StandardArray -> Res.string.builder_method_standard
        ScoreMethod.PointBuy -> Res.string.builder_method_point_buy
        ScoreMethod.Manual -> Res.string.builder_method_manual
    },
)

@Composable
internal fun BuilderStep.label(): String = stringResource(
    when (this) {
        BuilderStep.Race -> Res.string.builder_step_race
        BuilderStep.Class -> Res.string.builder_step_class
        BuilderStep.Background -> Res.string.builder_step_background
        BuilderStep.Abilities -> Res.string.builder_step_abilities
        BuilderStep.Skills -> Res.string.builder_step_skills
        BuilderStep.Review -> Res.string.builder_step_review
    },
)

/** "Spellbook" for one item, "Arrow ×20" for more. */
@Composable
internal fun EquipmentItemModel.label(): String =
    if (quantity == 1) name else stringResource(Res.string.sheet_equipment_item, name, quantity)
