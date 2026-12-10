package com.bernardo.whitelabel.sample.handbook.catalog.domain.usecase

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.handbook.catalog.domain.CatalogModel
import com.bernardo.whitelabel.sample.handbook.catalog.domain.DifficultyLevel
import com.bernardo.whitelabel.sample.handbook.common.FakeCurriculumRepository
import com.bernardo.whitelabel.sample.handbook.common.SampleCurriculum
import com.bernardo.whitelabel.sample.handbook.common.domain.DataError
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class GetCatalogUseCaseTest {

    @Test
    fun returnsAllTracksAndLessonsWhenNoFiltersAreSet() = runTest {
        val useCase = GetCatalogUseCase(FakeCurriculumRepository())

        val result = assertIs<DataResult.Success<CatalogModel>>(useCase(GetCatalogUseCase.Params()))

        assertEquals(expected = SampleCurriculum.tracks, actual = result.value.tracks)
        assertEquals(expected = SampleCurriculum.lessons, actual = result.value.lessons)
    }

    @Test
    fun filtersByTrackDifficultyAndKeywordAcrossTitleTagsAndTrack() = runTest {
        val useCase = GetCatalogUseCase(FakeCurriculumRepository())

        val byTrack = assertIs<DataResult.Success<CatalogModel>>(
            useCase(GetCatalogUseCase.Params(trackId = "jetpack-compose")),
        )
        assertEquals(
            expected = listOf("compose-state-hoisting", "compose-side-effects"),
            actual = byTrack.value.lessons.map { it.id },
        )

        val byDifficulty = assertIs<DataResult.Success<CatalogModel>>(
            useCase(GetCatalogUseCase.Params(difficulty = DifficultyLevel.ADVANCED)),
        )
        assertEquals(
            expected = listOf("compose-side-effects"),
            actual = byDifficulty.value.lessons.map { it.id },
        )

        val byTag = assertIs<DataResult.Success<CatalogModel>>(
            useCase(GetCatalogUseCase.Params(query = "  UDF ")),
        )
        assertEquals(
            expected = listOf("compose-state-hoisting"),
            actual = byTag.value.lessons.map { it.id },
        )
    }

    @Test
    fun propagatesRepositoryFailure() = runTest {
        val repository = FakeCurriculumRepository(lessonsResult = DataResult.Failure(DataError.Network))
        val useCase = GetCatalogUseCase(repository)

        val failure = assertIs<DataResult.Failure<DataError>>(useCase(GetCatalogUseCase.Params()))

        assertEquals(expected = DataError.Network, actual = failure.error)
    }
}
