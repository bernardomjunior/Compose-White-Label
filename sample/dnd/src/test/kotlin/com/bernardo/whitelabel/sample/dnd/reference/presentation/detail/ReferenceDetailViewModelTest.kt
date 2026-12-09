package com.bernardo.whitelabel.sample.dnd.reference.presentation.detail

import app.cash.turbine.test
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceKind
import com.bernardo.whitelabel.sample.dnd.reference.domain.usecase.GetReferenceDocumentUseCase
import com.bernardo.whitelabel.sample.dnd.reference.presentation.FakeReferenceRepository
import com.bernardo.whitelabel.sample.dnd.reference.presentation.PreviewReference
import com.bernardo.whitelabel.sample.dnd.reference.presentation.ReferenceDetailAction
import com.bernardo.whitelabel.sample.dnd.reference.presentation.ReferenceDetailUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class ReferenceDetailViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(
        kind: ReferenceKind = ReferenceKind.Classes,
        index: String = "wizard",
        repository: FakeReferenceRepository = FakeReferenceRepository(),
    ) = ReferenceDetailViewModel(
        kind = kind,
        index = index,
        getReferenceDocument = GetReferenceDocumentUseCase(repository),
    )

    @Test
    fun loadsTheEntryForItsKindAndIndex() = runTest(dispatcher) {
        val repository = FakeReferenceRepository()
        val viewModel = viewModel(repository = repository)

        viewModel.state.test {
            assertEquals(expected = ReferenceDetailUiState.Loading, actual = awaitItem())
            assertEquals(
                expected = ReferenceDetailUiState.Content(PreviewReference.wizard),
                actual = awaitItem(),
            )
        }
        assertEquals(expected = listOf(ReferenceKind.Classes to "wizard"), actual = repository.detailCalls)
    }

    @Test
    fun errorThenRetryShowsTheEntry() = runTest(dispatcher) {
        val repository = FakeReferenceRepository(
            detailResults = listOf(DataResult.Failure(DataError.NotFound), DataResult.Success(PreviewReference.wizard)),
        )
        val viewModel = viewModel(repository = repository)

        viewModel.state.test {
            assertEquals(expected = ReferenceDetailUiState.Loading, actual = awaitItem())
            assertEquals(expected = ReferenceDetailUiState.Error(DataError.NotFound), actual = awaitItem())

            viewModel.onAction(ReferenceDetailAction.Retry)

            assertEquals(expected = ReferenceDetailUiState.Loading, actual = awaitItem())
            assertEquals(
                expected = ReferenceDetailUiState.Content(PreviewReference.wizard),
                actual = awaitItem(),
            )
        }
    }
}
