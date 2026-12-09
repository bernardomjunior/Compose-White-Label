package com.bernardo.whitelabel.sample.dnd.common.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** `{ "count": n, "results": [...] }`, the shape of every list endpoint. */
@Serializable
internal data class ResourceListResponse(
    @SerialName("count") val count: Int,
    @SerialName("results") val results: List<ResourceRefResponse>,
)

/** A link to another resource: `{ "index", "name", "url" }`. */
@Serializable
internal data class ResourceRefResponse(
    @SerialName("index") val index: String,
    @SerialName("name") val name: String,
    @SerialName("url") val url: String? = null,
    /** Only on spell list entries. */
    @SerialName("level") val level: Int? = null,
)
