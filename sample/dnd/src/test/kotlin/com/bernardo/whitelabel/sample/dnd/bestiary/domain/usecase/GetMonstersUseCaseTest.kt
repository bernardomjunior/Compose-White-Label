package com.bernardo.whitelabel.sample.dnd.bestiary.domain.usecase

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterSummaryModel
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.FakeMonsterRepository
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class GetMonstersUseCaseTest {

    private val goblin = MonsterSummaryModel(index = "goblin", name = "Goblin")
    private val acolyte = MonsterSummaryModel(index = "acolyte", name = "Acolyte")
    private val wolf = MonsterSummaryModel(index = "wolf", name = "Wolf")

    @Test
    fun delegatesSingleQueryAndRatingWhenOnlyRatingsIsNull() = runTest {
        val repository = FakeMonsterRepository(listResults = listOf(DataResult.Success(listOf(goblin))))
        val useCase = GetMonstersUseCase(repository)

        val result = useCase(GetMonstersUseCase.Params(query = "gob", challengeRating = 0.25))

        assertEquals(expected = DataResult.Success(listOf(goblin)), actual = result)
        assertEquals(expected = listOf<Pair<String, Double?>>("gob" to 0.25), actual = repository.listCalls)
    }

    @Test
    fun mergesDeduplicatesAndSortsWhenOnlyRatingsIsProvided() = runTest {
        val repository = FakeMonsterRepository(
            listResults = listOf(
                DataResult.Success(listOf(wolf, goblin)),
                DataResult.Success(listOf(goblin, acolyte)),
            ),
        )
        val useCase = GetMonstersUseCase(repository)

        val result = useCase(GetMonstersUseCase.Params(query = "", onlyRatings = listOf(0.25, 0.5)))

        assertEquals(expected = DataResult.Success(listOf(acolyte, goblin, wolf)), actual = result)
        assertEquals(
            expected = listOf<Pair<String, Double?>>("" to 0.25, "" to 0.5),
            actual = repository.listCalls,
        )
    }

    @Test
    fun returnsEmptyWithoutCallingRepositoryWhenOnlyRatingsIsEmpty() = runTest {
        val repository = FakeMonsterRepository()
        val useCase = GetMonstersUseCase(repository)

        val result = useCase(GetMonstersUseCase.Params(query = "", onlyRatings = emptyList()))

        assertEquals(expected = DataResult.Success(emptyList()), actual = result)
        assertEquals(expected = emptyList(), actual = repository.listCalls)
    }

    @Test
    fun returnsFailureWhenAnyRatingRequestFails() = runTest {
        val repository = FakeMonsterRepository(
            listResults = listOf(
                DataResult.Success(listOf(goblin)),
                DataResult.Failure(DataError.Network),
            ),
        )
        val useCase = GetMonstersUseCase(repository)

        val result = useCase(GetMonstersUseCase.Params(query = "", onlyRatings = listOf(0.25, 0.5)))

        assertEquals(expected = DataResult.Failure(DataError.Network), actual = result)
    }
}
