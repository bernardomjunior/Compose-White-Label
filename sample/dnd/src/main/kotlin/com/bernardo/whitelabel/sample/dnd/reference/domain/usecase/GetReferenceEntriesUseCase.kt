package com.bernardo.whitelabel.sample.dnd.reference.domain.usecase

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.common.usecase.UseCase
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceEntryModel
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceKind
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceRepository

/** Loads every reference entry of a given [ReferenceKind]. */
class GetReferenceEntriesUseCase(private val repository: ReferenceRepository) :
    UseCase<ReferenceKind, DataResult<List<ReferenceEntryModel>, DataError>> {
    override suspend fun invoke(params: ReferenceKind): DataResult<List<ReferenceEntryModel>, DataError> =
        repository.entries(params)
}
