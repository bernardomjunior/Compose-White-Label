package com.bernardo.whitelabel.sample.dnd.character.data

import com.bernardo.whitelabel.sample.dnd.character.domain.BackgroundOptionModel
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterOptionModel
import com.bernardo.whitelabel.sample.dnd.character.domain.ClassOptionModel
import com.bernardo.whitelabel.sample.dnd.character.domain.EquipmentItemModel
import com.bernardo.whitelabel.sample.dnd.character.domain.RaceOptionModel
import com.bernardo.whitelabel.sample.dnd.character.domain.Skill
import com.bernardo.whitelabel.sample.dnd.common.data.remote.ResourceListResponse
import com.bernardo.whitelabel.sample.dnd.common.domain.Ability

internal fun ResourceListResponse.toOptions(): List<CharacterOptionModel> =
    results.map { CharacterOptionModel(index = it.index, name = it.name) }.sortedBy { it.name.lowercase() }

internal fun BuilderRaceResponse.toRaceOption() = RaceOptionModel(
    option = CharacterOptionModel(index = index, name = name),
    speed = speed,
    abilityBonuses = abilityBonuses
        .mapNotNull { bonus -> Ability.fromApiIndex(bonus.abilityScore.index)?.let { it to bonus.bonus } }
        .groupBy(keySelector = { it.first }, valueTransform = { it.second })
        .mapValues { (_, bonuses) -> bonuses.sum() },
)

/**
 * The skill choice is the first proficiency choice that offers skills (some classes also have a
 * tool or instrument choice, which the builder does not offer yet).
 */
internal fun BuilderClassResponse.toClassOption(): ClassOptionModel {
    val skillChoice = proficiencyChoices.firstNotNullOfOrNull { choice ->
        val skills = choice.from?.options.orEmpty().mapNotNull { option ->
            option.item?.let { Skill.fromApiIndex(it.index) }
        }
        if (skills.isEmpty()) null else choice.choose to skills.distinct()
    }
    return ClassOptionModel(
        option = CharacterOptionModel(index = index, name = name),
        hitDie = hitDie,
        savingThrows = savingThrows.mapNotNull { Ability.fromApiIndex(it.index) }.toSet(),
        skillCount = skillChoice?.first ?: 0,
        skillOptions = skillChoice?.second.orEmpty(),
        equipment = startingEquipment.map { it.toItem() },
        equipmentChoices = startingEquipmentOptions.mapNotNull { it.desc?.takeIf(String::isNotBlank) },
    )
}

internal fun BuilderBackgroundResponse.toBackgroundOption() = BackgroundOptionModel(
    option = CharacterOptionModel(index = index, name = name),
    skills = startingProficiencies.mapNotNull { Skill.fromApiIndex(it.index) }.toSet(),
    equipment = startingEquipment.map { it.toItem() },
)

private fun CountedRefResponse.toItem() = EquipmentItemModel(name = equipment.name, quantity = quantity)
