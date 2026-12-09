package com.bernardo.whitelabel.sample.dnd.character.presentation

import com.bernardo.whitelabel.sample.dnd.character.domain.usecase.DeleteCharacterUseCase
import com.bernardo.whitelabel.sample.dnd.character.domain.usecase.ObserveCharacterUseCase
import com.bernardo.whitelabel.sample.dnd.character.domain.usecase.ObserveCharactersUseCase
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
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class CharactersViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun theListFollowsTheRepository() = runTest(dispatcher) {
        val repository = FakeCharacterRepository()
        val viewModel = CharactersViewModel(ObserveCharactersUseCase(repository))
        assertEquals(expected = CharactersUiState.Loading, actual = viewModel.state.value)

        advanceUntilIdle()
        assertEquals(expected = CharactersUiState.Empty, actual = viewModel.state.value)

        repository.characters.value = listOf(PreviewCharacters.elara)
        advanceUntilIdle()
        assertEquals(
            expected = CharactersUiState.Content(listOf(PreviewCharacters.elara)),
            actual = viewModel.state.value,
        )
    }

    @Test
    fun aSheetShowsItsCharacterUntilDeleted() = runTest(dispatcher) {
        val repository = FakeCharacterRepository(listOf(PreviewCharacters.elara, PreviewCharacters.brom))
        val viewModel = CharacterSheetViewModel(
            id = PreviewCharacters.elara.id,
            observeCharacter = ObserveCharacterUseCase(repository),
            deleteCharacter = DeleteCharacterUseCase(repository),
        )
        advanceUntilIdle()
        assertEquals(
            expected = CharacterSheetUiState.Content(PreviewCharacters.elara),
            actual = viewModel.state.value,
        )

        viewModel.onAction(CharacterSheetAction.Delete)
        advanceUntilIdle()

        assertEquals(expected = CharacterSheetUiState.Missing, actual = viewModel.state.value)
        assertEquals(expected = listOf(PreviewCharacters.brom), actual = repository.characters.value)
    }

    @Test
    fun detailKeysRoundTrip() {
        assertEquals(expected = 42L, actual = CharacterKeys.characterId(CharacterKeys.character(42)))
        assertNull(CharacterKeys.characterId(CharacterKeys.builder(3)))
        assertEquals(expected = true, actual = CharacterKeys.isBuilder(CharacterKeys.builder(3)))
        assertNull(CharacterKeys.characterId("character/abc"))
    }
}
