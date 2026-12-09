package com.bernardo.whitelabel.sample.dnd.common.domain.usecase

import com.bernardo.whitelabel.sample.dnd.common.FakeFavoriteRepository
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class FavoriteUseCasesTest {

    private val goblin = FavoriteModel(kind = FavoriteKind.Monster, index = "goblin", name = "Goblin")
    private val fireball = FavoriteModel(kind = FavoriteKind.Spell, index = "fireball", name = "Fireball", level = 3)

    @Test
    fun observeFavoriteIndexesFiltersByKind() = runTest {
        val repository = FakeFavoriteRepository(listOf(goblin, fireball))
        val observeIndexes = ObserveFavoriteIndexesUseCase(repository)

        assertEquals(expected = setOf("goblin"), actual = observeIndexes(FavoriteKind.Monster).first())
        assertEquals(expected = setOf("fireball"), actual = observeIndexes(FavoriteKind.Spell).first())
    }

    @Test
    fun toggleFavoriteAddsWhenAbsentAndRemovesWhenPresent() = runTest {
        val repository = FakeFavoriteRepository()
        val toggle = ToggleFavoriteUseCase(repository)

        toggle(ToggleFavoriteUseCase.Params(favorite = goblin, isFavorite = false))
        assertEquals(expected = listOf(goblin), actual = repository.current)

        toggle(ToggleFavoriteUseCase.Params(favorite = goblin, isFavorite = true))
        assertEquals(expected = emptyList(), actual = repository.current)
    }

    @Test
    fun removeFavoriteDeletesOnlyMatchingEntry() = runTest {
        val repository = FakeFavoriteRepository(listOf(goblin, fireball))
        val remove = RemoveFavoriteUseCase(repository)

        remove(RemoveFavoriteUseCase.Params(kind = FavoriteKind.Monster, index = "goblin"))

        assertEquals(expected = listOf(fireball), actual = repository.current)
    }
}
