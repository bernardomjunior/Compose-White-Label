package com.bernardo.whitelabel.sample.dnd.reference.presentation.list

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceEntryModel
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceKind
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceRepository
import com.bernardo.whitelabel.sample.dnd.reference.domain.usecase.GetReferenceEntriesUseCase
import com.bernardo.whitelabel.sample.dnd.reference.presentation.FakeReferenceRepository
import com.bernardo.whitelabel.sample.dnd.reference.presentation.PreviewReference
import com.bernardo.whitelabel.sample.dnd.reference.presentation.ReferenceAction
import com.bernardo.whitelabel.sample.dnd.reference.presentation.ReferenceListState
import com.bernardo.whitelabel.sample.dnd.reference.presentation.entryKey
import com.bernardo.whitelabel.sample.dnd.reference.presentation.parseEntryKey
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class ReferenceViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val conditions = listOf(
        ReferenceEntryModel(index = "blinded", name = "Blinded"),
        ReferenceEntryModel(index = "prone", name = "Prone"),
    )

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(repository: ReferenceRepository = FakeReferenceRepository()) =
        ReferenceViewModel(GetReferenceEntriesUseCase(repository))

    @Test
    fun startsOnClassesAndLoadsThem() = runTest(dispatcher) {
        val repository = FakeReferenceRepository()
        val viewModel = viewModel(repository)

        assertEquals(expected = ReferenceListState.Loading, actual = viewModel.state.value.list)
        advanceUntilIdle()

        assertEquals(expected = ReferenceKind.Classes, actual = viewModel.state.value.kind)
        assertEquals(
            expected = ReferenceListState.Content(PreviewReference.classes),
            actual = viewModel.state.value.list,
        )
        assertEquals(expected = listOf(ReferenceKind.Classes), actual = repository.listCalls)
    }

    @Test
    fun selectingAKindLoadsItsList() = runTest(dispatcher) {
        val repository =
            FakeReferenceRepository(mapOf(ReferenceKind.Conditions to listOf(DataResult.Success(conditions))))
        val viewModel = viewModel(repository)
        advanceUntilIdle()

        viewModel.onAction(ReferenceAction.KindSelected(ReferenceKind.Conditions))
        advanceUntilIdle()

        assertEquals(expected = ReferenceKind.Conditions, actual = viewModel.state.value.kind)
        assertEquals(expected = ReferenceListState.Content(conditions), actual = viewModel.state.value.list)
        assertEquals(
            expected = listOf(ReferenceKind.Classes, ReferenceKind.Conditions),
            actual = repository.listCalls,
        )
    }

    @Test
    fun theOldKindsEntriesAreNeverShownUnderTheNewKind() = runTest(dispatcher) {
        val gate = CompletableDeferred<Unit>()
        val repository = object : ReferenceRepository {
            override suspend fun entries(kind: ReferenceKind): DataResult<List<ReferenceEntryModel>, DataError> {
                if (kind == ReferenceKind.Conditions) gate.await()
                return DataResult.Success(
                    if (kind ==
                        ReferenceKind.Conditions
                    ) {
                        conditions
                    } else {
                        PreviewReference.classes
                    },
                )
            }

            override suspend fun document(kind: ReferenceKind, index: String) = DataResult.Failure(DataError.NotFound)
        }
        val viewModel = viewModel(repository)
        advanceUntilIdle()

        viewModel.onAction(ReferenceAction.KindSelected(ReferenceKind.Conditions))
        runCurrent()

        // The new kind is selected, its request is still waiting, and the old list is gone.
        assertEquals(expected = ReferenceKind.Conditions, actual = viewModel.state.value.kind)
        assertEquals(expected = ReferenceListState.Loading, actual = viewModel.state.value.list)

        gate.complete(Unit)
        advanceUntilIdle()

        assertEquals(expected = ReferenceListState.Content(conditions), actual = viewModel.state.value.list)
    }

    @Test
    fun selectingTheSameKindAgainDoesNothing() = runTest(dispatcher) {
        val repository = FakeReferenceRepository()
        val viewModel = viewModel(repository)
        advanceUntilIdle()

        viewModel.onAction(ReferenceAction.KindSelected(ReferenceKind.Classes))
        advanceUntilIdle()

        assertEquals(expected = 1, actual = repository.listCalls.size)
    }

    @Test
    fun searchFiltersOnTheDeviceIgnoringCaseWithoutNewRequests() = runTest(dispatcher) {
        val repository = FakeReferenceRepository()
        val viewModel = viewModel(repository)
        advanceUntilIdle()

        viewModel.onAction(ReferenceAction.QueryChanged(" WIZ "))
        advanceUntilIdle()

        assertEquals(expected = " WIZ ", actual = viewModel.state.value.query)
        assertEquals(
            expected = ReferenceListState.Content(listOf(ReferenceEntryModel(index = "wizard", name = "Wizard"))),
            actual = viewModel.state.value.list,
        )
        assertEquals(expected = 1, actual = repository.listCalls.size)
    }

    @Test
    fun aSearchWithoutMatchesShowsTheEmptyStateAndClearingBringsTheListBack() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onAction(ReferenceAction.QueryChanged("zzz"))
        advanceUntilIdle()
        assertEquals(expected = ReferenceListState.Empty, actual = viewModel.state.value.list)

        viewModel.onAction(ReferenceAction.QueryChanged(""))
        advanceUntilIdle()
        assertEquals(
            expected = ReferenceListState.Content(PreviewReference.classes),
            actual = viewModel.state.value.list,
        )
    }

    @Test
    fun theSearchStartsClosedAndClosingItClearsTheSearch() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()
        assertEquals(expected = false, actual = viewModel.state.value.isSearchOpen)

        viewModel.onAction(ReferenceAction.SearchOpened)
        viewModel.onAction(ReferenceAction.QueryChanged("wiz"))
        advanceUntilIdle()
        assertEquals(expected = true, actual = viewModel.state.value.isSearchOpen)
        assertEquals(
            expected = ReferenceListState.Content(listOf(ReferenceEntryModel(index = "wizard", name = "Wizard"))),
            actual = viewModel.state.value.list,
        )

        viewModel.onAction(ReferenceAction.SearchClosed)
        advanceUntilIdle()
        assertEquals(expected = false, actual = viewModel.state.value.isSearchOpen)
        assertEquals(expected = "", actual = viewModel.state.value.query)
        assertEquals(
            expected = ReferenceListState.Content(PreviewReference.classes),
            actual = viewModel.state.value.list,
        )
    }

    @Test
    fun theSearchStaysWhenTheKindChanges() = runTest(dispatcher) {
        val repository =
            FakeReferenceRepository(mapOf(ReferenceKind.Conditions to listOf(DataResult.Success(conditions))))
        val viewModel = viewModel(repository)
        advanceUntilIdle()

        viewModel.onAction(ReferenceAction.QueryChanged("pro"))
        viewModel.onAction(ReferenceAction.KindSelected(ReferenceKind.Conditions))
        advanceUntilIdle()

        assertEquals(
            expected = ReferenceListState.Content(listOf(ReferenceEntryModel(index = "prone", name = "Prone"))),
            actual = viewModel.state.value.list,
        )
    }

    @Test
    fun errorThenRetryLoadsAgain() = runTest(dispatcher) {
        val repository = FakeReferenceRepository(
            mapOf(
                ReferenceKind.Classes to listOf(
                    DataResult.Failure(DataError.Network),
                    DataResult.Success(PreviewReference.classes),
                ),
            ),
        )
        val viewModel = viewModel(repository)
        advanceUntilIdle()
        assertEquals(expected = ReferenceListState.Error(DataError.Network), actual = viewModel.state.value.list)

        viewModel.onAction(ReferenceAction.Retry)
        advanceUntilIdle()

        assertEquals(
            expected = ReferenceListState.Content(PreviewReference.classes),
            actual = viewModel.state.value.list,
        )
        assertEquals(expected = 2, actual = repository.listCalls.size)
    }

    @Test
    fun keysRoundTrip() {
        assertEquals(expected = "Classes/wizard", actual = entryKey(kind = ReferenceKind.Classes, index = "wizard"))
        assertEquals(
            expected = ReferenceKind.Rules to "time",
            actual = parseEntryKey(entryKey(kind = ReferenceKind.Rules, index = "time")),
        )
        assertEquals(expected = null, actual = parseEntryKey("Spells/fireball"))
    }
}
