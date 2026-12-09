package com.bernardo.whitelabel.sample.dnd.reference.data

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.common.result.map
import com.bernardo.whitelabel.sample.dnd.common.data.ResourceListDto
import com.bernardo.whitelabel.sample.dnd.common.data.SrdApi
import com.bernardo.whitelabel.sample.dnd.common.data.get
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceDocumentModel
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceEntryModel
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceKind
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceRepository

internal class ReferenceRepositoryImpl(private val api: SrdApi) : ReferenceRepository {

    override suspend fun entries(kind: ReferenceKind): DataResult<List<ReferenceEntryModel>, DataError> =
        api.get<ResourceListDto>("/${kind.path}").map { it.toReferenceEntries() }

    override suspend fun document(kind: ReferenceKind, index: String): DataResult<ReferenceDocumentModel, DataError> {
        val path = "/${kind.path}/$index"
        return when (kind) {
            ReferenceKind.Classes -> api.get<ClassDto>(path).map { it.toDocument() }
            ReferenceKind.Races -> api.get<RaceDto>(path).map { it.toDocument() }
            ReferenceKind.Equipment -> api.get<EquipmentDto>(path).map { it.toDocument() }
            ReferenceKind.Conditions -> api.get<ConditionDto>(path).map { it.toDocument() }
            ReferenceKind.Rules -> api.get<RuleDto>(path).map { it.toDocument() }
        }
    }
}
