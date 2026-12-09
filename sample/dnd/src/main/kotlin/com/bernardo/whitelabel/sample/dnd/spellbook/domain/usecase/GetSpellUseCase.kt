package com.bernardo.whitelabel.sample.dnd.spellbook.domain.usecase

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.common.usecase.UseCase
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellModel
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellRepository

/** Loads the full description of one spell by its API index. */
class GetSpellUseCase(private val repository: SpellRepository) : UseCase<String, DataResult<SpellModel, DataError>> {
    override suspend fun invoke(params: String): DataResult<SpellModel, DataError> = repository.spell(params)
}
