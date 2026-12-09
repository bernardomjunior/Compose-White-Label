package com.bernardo.whitelabel.sample.dnd.character.data

import com.bernardo.whitelabel.sample.dnd.common.data.remote.ResourceRefResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Only the fields the builder reads; unknown keys are ignored. The reference feature has its own
// responses for the same endpoints because it reads other fields (features do not share folders).

@Serializable
internal data class BuilderClassResponse(
    @SerialName("index") val index: String,
    @SerialName("name") val name: String,
    @SerialName("hit_die") val hitDie: Int = 0,
    @SerialName("saving_throws") val savingThrows: List<ResourceRefResponse> = emptyList(),
    @SerialName("proficiency_choices") val proficiencyChoices: List<ChoiceResponse> = emptyList(),
    @SerialName("starting_equipment") val startingEquipment: List<CountedRefResponse> = emptyList(),
    @SerialName("starting_equipment_options") val startingEquipmentOptions: List<ChoiceResponse> = emptyList(),
)

@Serializable
internal data class BuilderRaceResponse(
    @SerialName("index") val index: String,
    @SerialName("name") val name: String,
    @SerialName("speed") val speed: Int = 0,
    @SerialName("ability_bonuses") val abilityBonuses: List<BonusResponse> = emptyList(),
)

@Serializable
internal data class BuilderBackgroundResponse(
    @SerialName("index") val index: String,
    @SerialName("name") val name: String,
    @SerialName("starting_proficiencies") val startingProficiencies: List<ResourceRefResponse> = emptyList(),
    @SerialName("starting_equipment") val startingEquipment: List<CountedRefResponse> = emptyList(),
)

@Serializable
internal data class BonusResponse(
    @SerialName("ability_score") val abilityScore: ResourceRefResponse,
    @SerialName("bonus") val bonus: Int,
)

@Serializable
internal data class CountedRefResponse(
    @SerialName("equipment") val equipment: ResourceRefResponse,
    @SerialName("quantity") val quantity: Int = 1,
)

/** An API "choice": pick [choose] from [from]. Only plain references are read from the options. */
@Serializable
internal data class ChoiceResponse(
    @SerialName("desc") val desc: String? = null,
    @SerialName("choose") val choose: Int = 0,
    @SerialName("from") val from: OptionSetResponse? = null,
)

@Serializable
internal data class OptionSetResponse(@SerialName("options") val options: List<OptionResponse> = emptyList())

@Serializable
internal data class OptionResponse(
    @SerialName("option_type") val optionType: String? = null,
    /** Present when [optionType] is `reference`. */
    @SerialName("item") val item: ResourceRefResponse? = null,
)
