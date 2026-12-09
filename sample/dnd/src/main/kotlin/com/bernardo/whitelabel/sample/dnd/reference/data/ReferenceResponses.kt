package com.bernardo.whitelabel.sample.dnd.reference.data

import com.bernardo.whitelabel.sample.dnd.common.data.remote.ResourceRefResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Only the fields the app shows; unknown keys are ignored.

@Serializable
internal data class ClassResponse(
    @SerialName("index") val index: String,
    @SerialName("name") val name: String,
    @SerialName("hit_die") val hitDie: Int = 0,
    @SerialName("saving_throws") val savingThrows: List<ResourceRefResponse> = emptyList(),
    @SerialName("proficiencies") val proficiencies: List<ResourceRefResponse> = emptyList(),
    @SerialName("proficiency_choices") val proficiencyChoices: List<DescResponse> = emptyList(),
    @SerialName("starting_equipment") val startingEquipment: List<CountedEquipmentResponse> = emptyList(),
    @SerialName("starting_equipment_options") val startingEquipmentOptions: List<DescResponse> = emptyList(),
    @SerialName("subclasses") val subclasses: List<ResourceRefResponse> = emptyList(),
    @SerialName("spellcasting") val spellcasting: SpellcastingResponse? = null,
)

@Serializable
internal data class DescResponse(@SerialName("desc") val desc: String = "")

@Serializable
internal data class CountedEquipmentResponse(
    @SerialName("equipment") val equipment: ResourceRefResponse,
    @SerialName("quantity") val quantity: Int = 1,
)

@Serializable
internal data class SpellcastingResponse(
    @SerialName("spellcasting_ability") val ability: ResourceRefResponse? = null,
    @SerialName("info") val info: List<SpellcastingInfoResponse> = emptyList(),
)

@Serializable
internal data class SpellcastingInfoResponse(
    @SerialName("name") val name: String,
    @SerialName("desc") val desc: List<String> = emptyList(),
)

@Serializable
internal data class RaceResponse(
    @SerialName("index") val index: String,
    @SerialName("name") val name: String,
    @SerialName("speed") val speed: Int = 0,
    @SerialName("size") val size: String? = null,
    @SerialName("ability_bonuses") val abilityBonuses: List<AbilityBonusResponse> = emptyList(),
    @SerialName("age") val age: String? = null,
    @SerialName("alignment") val alignment: String? = null,
    @SerialName("size_description") val sizeDescription: String? = null,
    @SerialName("languages") val languages: List<ResourceRefResponse> = emptyList(),
    @SerialName("language_desc") val languageDescription: String? = null,
    @SerialName("traits") val traits: List<ResourceRefResponse> = emptyList(),
    @SerialName("subraces") val subraces: List<ResourceRefResponse> = emptyList(),
)

@Serializable
internal data class AbilityBonusResponse(
    @SerialName("ability_score") val abilityScore: ResourceRefResponse,
    @SerialName("bonus") val bonus: Int,
)

@Serializable
internal data class EquipmentResponse(
    @SerialName("index") val index: String,
    @SerialName("name") val name: String,
    @SerialName("desc") val desc: List<String> = emptyList(),
    @SerialName("equipment_category") val category: ResourceRefResponse? = null,
    @SerialName("category_range") val categoryRange: String? = null,
    @SerialName("cost") val cost: CostResponse? = null,
    @SerialName("weight") val weight: Double? = null,
    @SerialName("damage") val damage: DamageResponse? = null,
    @SerialName("two_handed_damage") val twoHandedDamage: DamageResponse? = null,
    @SerialName("range") val range: RangeResponse? = null,
    @SerialName("armor_class") val armorClass: ArmorClassInfoResponse? = null,
    @SerialName("properties") val properties: List<ResourceRefResponse> = emptyList(),
    @SerialName("contents") val contents: List<PackItemResponse> = emptyList(),
)

@Serializable
internal data class CostResponse(@SerialName("quantity") val quantity: Double, @SerialName("unit") val unit: String)

@Serializable
internal data class DamageResponse(
    @SerialName("damage_dice") val dice: String,
    @SerialName("damage_type") val type: ResourceRefResponse? = null,
)

@Serializable
internal data class RangeResponse(
    @SerialName("normal") val normal: Int? = null,
    @SerialName("long") val long: Int? = null,
)

@Serializable
internal data class ArmorClassInfoResponse(
    @SerialName("base") val base: Int,
    @SerialName("dex_bonus") val dexBonus: Boolean = false,
    @SerialName("max_bonus") val maxBonus: Int? = null,
)

@Serializable
internal data class PackItemResponse(
    @SerialName("item") val item: ResourceRefResponse,
    @SerialName("quantity") val quantity: Int = 1,
)

@Serializable
internal data class ConditionResponse(
    @SerialName("index") val index: String,
    @SerialName("name") val name: String,
    @SerialName("desc") val desc: List<String> = emptyList(),
)

@Serializable
internal data class RuleResponse(
    @SerialName("index") val index: String,
    @SerialName("name") val name: String,
    /** One text with paragraphs separated by blank lines and `**bold**` marks. Absent on top-level rules. */
    @SerialName("desc") val desc: String? = null,
    @SerialName("parent") val parent: ResourceRefResponse? = null,
    @SerialName("children") val children: List<ResourceRefResponse> = emptyList(),
)
