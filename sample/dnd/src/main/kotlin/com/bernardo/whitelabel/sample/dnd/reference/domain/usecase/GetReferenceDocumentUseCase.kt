package com.bernardo.whitelabel.sample.dnd.reference.domain.usecase

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.common.usecase.UseCase
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceDocumentModel
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceKind
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceRepository

/** Loads the full document of one reference entry by its [ReferenceKind] and API index. */
class GetReferenceDocumentUseCase(private val repository: ReferenceRepository) :
    UseCase<GetReferenceDocumentUseCase.Params, DataResult<ReferenceDocumentModel, DataError>> {

    data class Params(val kind: ReferenceKind, val index: String)

    override suspend fun invoke(params: Params): DataResult<ReferenceDocumentModel, DataError> =
        repository.document(kind = params.kind, index = params.index)
}
