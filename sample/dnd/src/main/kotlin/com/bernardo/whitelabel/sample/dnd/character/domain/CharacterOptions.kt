package com.bernardo.whitelabel.sample.dnd.character.domain

import com.bernardo.whitelabel.sample.dnd.common.domain.Ability

/** A race, class or background to pick from a list: its API index and name. */
data class CharacterOptionModel(val index: String, val name: String)

/** An item and how many. */
data class EquipmentItemModel(val name: String, val quantity: Int = 1)

/** What the builder needs from a race. Subraces are not offered yet. */
data class RaceOptionModel(val option: CharacterOptionModel, val speed: Int, val abilityBonuses: Map<Ability, Int>)

/** What the builder needs from a class at level 1. */
data class ClassOptionModel(
    val option: CharacterOptionModel,
    val hitDie: Int,
    val savingThrows: Set<Ability>,
    /** How many skills to pick from [skillOptions]. */
    val skillCount: Int,
    val skillOptions: List<Skill>,
    val equipment: List<EquipmentItemModel>,
    /** The equipment choices as the API words them ("(a) a dagger or (b) ..."), settled at the table. */
    val equipmentChoices: List<String>,
)

/** What the builder needs from a background. */
data class BackgroundOptionModel(
    val option: CharacterOptionModel,
    val skills: Set<Skill>,
    val equipment: List<EquipmentItemModel>,
)
