package com.bernardo.whitelabel.sample.dnd.bestiary.domain.usecase

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.common.usecase.UseCase
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterRepository
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterSummaryModel
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

/** How many challenge-rating requests run at the same time when filtering by multiple ratings. */
private const val MAX_PARALLEL_RATING_REQUESTS = 4

/**
 * Loads monster summaries matching a query, optionally filtered by one challenge rating or by
 * a set of challenge ratings (each rating is fetched and merged, deduplicated and sorted by name).
 */
class GetMonstersUseCase(private val repository: MonsterRepository) :
    UseCase<GetMonstersUseCase.Params, DataResult<List<MonsterSummaryModel>, DataError>> {

    data class Params(val query: String, val challengeRating: Double? = null, val onlyRatings: List<Double>? = null)

    override suspend fun invoke(params: Params): DataResult<List<MonsterSummaryModel>, DataError> =
        if (params.onlyRatings == null) {
            repository.monsters(query = params.query, challengeRating = params.challengeRating)
        } else {
            monstersOfRatings(query = params.query, ratings = params.onlyRatings)
        }

    private suspend fun monstersOfRatings(
        query: String,
        ratings: List<Double>,
    ): DataResult<List<MonsterSummaryModel>, DataError> {
        val found = mutableListOf<MonsterSummaryModel>()
        for (group in ratings.chunked(MAX_PARALLEL_RATING_REQUESTS)) {
            val results = coroutineScope {
                group.map { async { repository.monsters(query = query, challengeRating = it) } }.awaitAll()
            }
            for (result in results) {
                when (result) {
                    is DataResult.Success -> found += result.value
                    is DataResult.Failure -> return result
                }
            }
        }
        return DataResult.Success(found.distinctBy { it.index }.sortedBy { it.name })
    }
}
