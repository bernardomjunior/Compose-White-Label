package com.bernardo.whitelabel.sample.dnd.bestiary.data

import com.bernardo.whitelabel.sample.dnd.bestiary.domain.AbilityScoresModel
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterModel
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterSummaryModel
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterTraitModel
import com.bernardo.whitelabel.sample.dnd.common.data.remote.ResourceListResponse
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive

internal fun ResourceListResponse.toMonsterSummaries(): List<MonsterSummaryModel> =
    results.map { MonsterSummaryModel(index = it.index, name = it.name) }

/** [origin] is the API's scheme and host; the API sends the image as a path on it. */
internal fun MonsterResponse.toMonster(origin: String): MonsterModel = MonsterModel(
    index = index,
    name = name,
    size = size,
    type = type,
    subtype = subtype,
    alignment = alignment,
    armorClass = armorClass.firstOrNull()?.value,
    hitPoints = hitPoints,
    hitDice = hitDice,
    speeds = speed.textEntries(),
    abilityScores = AbilityScoresModel(
        strength = strength,
        dexterity = dexterity,
        constitution = constitution,
        intelligence = intelligence,
        wisdom = wisdom,
        charisma = charisma,
    ),
    challengeRating = challengeRating,
    xp = xp,
    senses = senses.textEntries(),
    languages = languages,
    specialAbilities = specialAbilities.map { it.toTrait() },
    actions = actions.map { it.toTrait() },
    legendaryActions = legendaryActions.map { it.toTrait() },
    reactions = reactions.map { it.toTrait() },
    imageUrl = image?.takeIf { it.isNotBlank() }?.let { origin + it },
)

private fun TraitResponse.toTrait() = MonsterTraitModel(name = name, description = desc)

/** Keeps entries whose value is text or a number; drops flags such as `"hover": true`. */
private fun Map<String, JsonElement>.textEntries(): List<Pair<String, String>> = mapNotNull { (key, value) ->
    val primitive = value as? JsonPrimitive ?: return@mapNotNull null
    if (!primitive.isString && primitive.content in setOf("true", "false")) return@mapNotNull null
    key to primitive.content
}
