package com.bernardo.whitelabel.sample.dnd.character.domain.usecase

import com.bernardo.whitelabel.sample.dnd.character.presentation.FakeCharacterOptionsRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class GetCharacterOptionsUseCaseTest {

    @Test
    fun loadsOptionsForEachKind() = runTest {
        val repository = FakeCharacterOptionsRepository()
        val useCase = GetCharacterOptionsUseCase(repository)

        assertEquals(expected = repository.races(), actual = useCase(CharacterOptionKind.Race))
        assertEquals(expected = repository.classes(), actual = useCase(CharacterOptionKind.CharacterClass))
        assertEquals(expected = repository.backgrounds(), actual = useCase(CharacterOptionKind.Background))
    }
}
