package com.bernardo.whitelabel.sample.dnd.spellbook.data

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.common.result.map
import com.bernardo.whitelabel.sample.dnd.common.data.remote.ResourceListResponse
import com.bernardo.whitelabel.sample.dnd.common.data.remote.SrdApi
import com.bernardo.whitelabel.sample.dnd.common.data.remote.get
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellModel
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellRepository
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellSchool
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellSummaryModel

internal class SpellRepositoryImpl(private val api: SrdApi) : SpellRepository {

    override suspend fun spells(
        query: String,
        level: Int?,
        school: SpellSchool?,
    ): DataResult<List<SpellSummaryModel>, DataError> {
        val params = buildMap {
            if (query.isNotBlank()) put(key = "name", value = query.trim())
            if (level != null) put(key = "level", value = level.toString())
            if (school != null) put(key = "school", value = school.index)
        }
        return api.get<ResourceListResponse>(path = "/spells", query = params).map { it.toSpellSummaries() }
    }

    override suspend fun spell(index: String): DataResult<SpellModel, DataError> =
        api.get<SpellResponse>("/spells/$index").map { it.toSpell() }
}
