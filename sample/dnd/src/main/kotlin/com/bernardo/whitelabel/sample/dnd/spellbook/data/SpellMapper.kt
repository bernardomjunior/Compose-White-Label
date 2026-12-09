package com.bernardo.whitelabel.sample.dnd.spellbook.data

import com.bernardo.whitelabel.sample.dnd.common.data.remote.ResourceListResponse
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellModel
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellSummaryModel

internal fun ResourceListResponse.toSpellSummaries(): List<SpellSummaryModel> =
    results.map { SpellSummaryModel(index = it.index, name = it.name, level = it.level ?: 0) }

internal fun SpellResponse.toSpell(): SpellModel = SpellModel(
    index = index,
    name = name,
    level = level,
    school = school.name,
    castingTime = castingTime,
    range = range,
    components = components,
    material = material,
    duration = duration,
    concentration = concentration,
    ritual = ritual,
    description = desc,
    higherLevel = higherLevel,
    classes = classes.map { it.name },
)
