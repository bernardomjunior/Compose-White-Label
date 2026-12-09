package com.bernardo.whitelabel.sample.dnd.character.data

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.common.result.map
import com.bernardo.whitelabel.sample.dnd.character.domain.BackgroundOptionModel
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterOptionModel
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterOptionsRepository
import com.bernardo.whitelabel.sample.dnd.character.domain.ClassOptionModel
import com.bernardo.whitelabel.sample.dnd.character.domain.RaceOptionModel
import com.bernardo.whitelabel.sample.dnd.common.data.remote.ResourceListResponse
import com.bernardo.whitelabel.sample.dnd.common.data.remote.SrdApi
import com.bernardo.whitelabel.sample.dnd.common.data.remote.get
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError

/** Reads builder options through [SrdApi], so they are cached and work offline once loaded. */
internal class CharacterOptionsRepositoryImpl(private val api: SrdApi) : CharacterOptionsRepository {

    override suspend fun races(): DataResult<List<CharacterOptionModel>, DataError> =
        api.get<ResourceListResponse>("/races").map { it.toOptions() }

    override suspend fun classes(): DataResult<List<CharacterOptionModel>, DataError> =
        api.get<ResourceListResponse>("/classes").map { it.toOptions() }

    override suspend fun backgrounds(): DataResult<List<CharacterOptionModel>, DataError> =
        api.get<ResourceListResponse>("/backgrounds").map { it.toOptions() }

    override suspend fun race(index: String): DataResult<RaceOptionModel, DataError> =
        api.get<BuilderRaceResponse>("/races/$index").map { it.toRaceOption() }

    override suspend fun characterClass(index: String): DataResult<ClassOptionModel, DataError> =
        api.get<BuilderClassResponse>("/classes/$index").map { it.toClassOption() }

    override suspend fun background(index: String): DataResult<BackgroundOptionModel, DataError> =
        api.get<BuilderBackgroundResponse>("/backgrounds/$index").map { it.toBackgroundOption() }
}
