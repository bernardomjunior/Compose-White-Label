package com.bernardo.whitelabel.sample.dnd.bestiary.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/** Monster detail as the API sends it. Only the fields the app uses; unknown keys are ignored. */
@Serializable
internal data class MonsterResponse(
    @SerialName("index") val index: String,
    @SerialName("name") val name: String,
    @SerialName("size") val size: String,
    @SerialName("type") val type: String,
    @SerialName("subtype") val subtype: String? = null,
    @SerialName("alignment") val alignment: String,
    @SerialName("armor_class") val armorClass: List<ArmorClassResponse> = emptyList(),
    @SerialName("hit_points") val hitPoints: Int,
    @SerialName("hit_dice") val hitDice: String,
    // Values are usually strings ("30 ft.") but can be booleans ("hover": true).
    @SerialName("speed") val speed: Map<String, JsonElement> = emptyMap(),
    @SerialName("strength") val strength: Int,
    @SerialName("dexterity") val dexterity: Int,
    @SerialName("constitution") val constitution: Int,
    @SerialName("intelligence") val intelligence: Int,
    @SerialName("wisdom") val wisdom: Int,
    @SerialName("charisma") val charisma: Int,
    // Values are strings ("60 ft.") or numbers (passive_perception).
    @SerialName("senses") val senses: Map<String, JsonElement> = emptyMap(),
    @SerialName("languages") val languages: String = "",
    @SerialName("challenge_rating") val challengeRating: Double,
    @SerialName("xp") val xp: Int = 0,
    @SerialName("special_abilities") val specialAbilities: List<TraitResponse> = emptyList(),
    @SerialName("actions") val actions: List<TraitResponse> = emptyList(),
    @SerialName("legendary_actions") val legendaryActions: List<TraitResponse> = emptyList(),
    @SerialName("reactions") val reactions: List<TraitResponse> = emptyList(),
    /** Path on the API host (`/api/images/monsters/lion.png`), absent for monsters without a picture. */
    @SerialName("image") val image: String? = null,
)

@Serializable
internal data class ArmorClassResponse(
    @SerialName("type") val type: String? = null,
    @SerialName("value") val value: Int,
)

@Serializable
internal data class TraitResponse(@SerialName("name") val name: String, @SerialName("desc") val desc: String = "")
