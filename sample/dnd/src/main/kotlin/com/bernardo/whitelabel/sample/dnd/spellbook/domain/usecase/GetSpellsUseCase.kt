package com.bernardo.whitelabel.sample.dnd.spellbook.domain.usecase

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.common.usecase.UseCase
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellRepository
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellSchool
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellSummaryModel

/** Loads spell summaries matching a query, optional level and optional school. */
class GetSpellsUseCase(private val repository: SpellRepository) :
    UseCase<GetSpellsUseCase.Params, DataResult<List<SpellSummaryModel>, DataError>> {

    data class Params(val query: String, val level: Int? = null, val school: SpellSchool? = null)

    override suspend fun invoke(params: Params): DataResult<List<SpellSummaryModel>, DataError> = repository.spells(
        query = params.query,
        level = params.level,
        school = params.school,
    )
}
