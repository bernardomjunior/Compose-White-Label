package com.bernardo.whitelabel.sample.handbook.catalog.presentation.detail

import app.cash.turbine.test
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.handbook.catalog.domain.usecase.GetLessonUseCase
import com.bernardo.whitelabel.sample.handbook.common.FakeCurriculumRepository
import com.bernardo.whitelabel.sample.handbook.common.SampleCurriculum
import com.bernardo.whitelabel.sample.handbook.common.domain.DataError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class LessonDetailViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun loadsLessonContentOnStart() = runTest(dispatcher) {
        val repository = FakeCurriculumRepository()
        val viewModel = LessonDetailViewModel(
            lessonId = SampleCurriculum.nullSafetyDetail.id,
            getLesson = GetLessonUseCase(repository),
        )

        viewModel.state.test {
            assertEquals(expected = LessonDetailUiState.Loading, actual = awaitItem())
            advanceUntilIdle()
            val content = assertIs<LessonDetailUiState.Content>(awaitItem())
            assertEquals(expected = SampleCurriculum.nullSafetyDetail, actual = content.lesson)
        }
    }

    @Test
    fun exposesNotFoundErrorAndRecoversOnRetry() = runTest(dispatcher) {
        var shouldFail = true
        val repository = FakeCurriculumRepository(
            lessonResult = {
                if (shouldFail) {
                    DataResult.Failure(DataError.Network)
                } else {
                    DataResult.Success(SampleCurriculum.nullSafetyDetail)
                }
            },
        )
        val viewModel = LessonDetailViewModel(
            lessonId = SampleCurriculum.nullSafetyDetail.id,
            getLesson = GetLessonUseCase(repository),
        )
        advanceUntilIdle()

        val failure = assertIs<LessonDetailUiState.Error>(viewModel.state.value)
        assertEquals(expected = DataError.Network, actual = failure.error)

        shouldFail = false
        viewModel.onAction(LessonDetailAction.Retry)
        advanceUntilIdle()

        val content = assertIs<LessonDetailUiState.Content>(viewModel.state.value)
        assertEquals(expected = SampleCurriculum.nullSafetyDetail.title, actual = content.lesson.title)
    }
}
