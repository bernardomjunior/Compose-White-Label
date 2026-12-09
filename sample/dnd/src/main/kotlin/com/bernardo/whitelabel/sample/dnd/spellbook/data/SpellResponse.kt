package com.bernardo.whitelabel.sample.dnd.spellbook.data

import com.bernardo.whitelabel.sample.dnd.common.data.remote.ResourceRefResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Spell detail as the API sends it. Only the fields the app uses; unknown keys are ignored. */
@Serializable
internal data class SpellResponse(
    @SerialName("index") val index: String,
    @SerialName("name") val name: String,
    @SerialName("level") val level: Int,
    @SerialName("school") val school: ResourceRefResponse,
    @SerialName("casting_time") val castingTime: String,
    @SerialName("range") val range: String,
    @SerialName("components") val components: List<String> = emptyList(),
    @SerialName("material") val material: String? = null,
    @SerialName("duration") val duration: String,
    @SerialName("concentration") val concentration: Boolean = false,
    @SerialName("ritual") val ritual: Boolean = false,
    @SerialName("desc") val desc: List<String> = emptyList(),
    @SerialName("higher_level") val higherLevel: List<String> = emptyList(),
    @SerialName("classes") val classes: List<ResourceRefResponse> = emptyList(),
)
