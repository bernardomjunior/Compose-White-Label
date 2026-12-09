package com.bernardo.whitelabel.sample.dnd.bestiary.data

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.common.result.map
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterModel
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterRepository
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterSummaryModel
import com.bernardo.whitelabel.sample.dnd.common.data.remote.ResourceListResponse
import com.bernardo.whitelabel.sample.dnd.common.data.remote.SrdApi
import com.bernardo.whitelabel.sample.dnd.common.data.remote.get
import com.bernardo.whitelabel.sample.dnd.common.data.remote.toQueryValue
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError

internal class MonsterRepositoryImpl(private val api: SrdApi) : MonsterRepository {

    override suspend fun monsters(
        query: String,
        challengeRating: Double?,
    ): DataResult<List<MonsterSummaryModel>, DataError> {
        val params = buildMap {
            if (query.isNotBlank()) put(key = "name", value = query.trim())
            if (challengeRating != null) put(key = "challenge_rating", value = challengeRating.toQueryValue())
        }
        return api.get<ResourceListResponse>(path = "/monsters", query = params).map { it.toMonsterSummaries() }
    }

    override suspend fun monster(index: String): DataResult<MonsterModel, DataError> =
        api.get<MonsterResponse>("/monsters/$index").map { it.toMonster(origin = api.origin) }
}
