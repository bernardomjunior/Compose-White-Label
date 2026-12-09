package com.bernardo.whitelabel.sample.dnd.common.data.repository

import com.bernardo.whitelabel.sample.dnd.common.data.db.inMemoryDndDatabase
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteModel
import com.bernardo.whitelabel.sample.dnd.common.domain.observeIndexes
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** Runs the real Room database (in memory, bundled SQLite) on the JVM. */
class FavoriteRepositoryImplTest {

    private val database = inMemoryDndDatabase()

    private var clock = 0L
    private val repository = FavoriteRepositoryImpl(dao = database.favoriteDao(), now = { ++clock })

    private val goblin = FavoriteModel(kind = FavoriteKind.Monster, index = "goblin", name = "Goblin")
    private val fireball = FavoriteModel(kind = FavoriteKind.Spell, index = "fireball", name = "Fireball", level = 3)

    @AfterTest
    fun tearDown() = database.close()

    @Test
    fun startsEmpty() = runTest {
        assertEquals(expected = emptyList(), actual = repository.observeAll().first())
    }

    @Test
    fun savedFavoritesComeBackNewestFirstWithTheirLevel() = runTest {
        repository.add(goblin)
        repository.add(fireball)

        assertEquals(expected = listOf(fireball, goblin), actual = repository.observeAll().first())
    }

    @Test
    fun addingTheSameFavoriteTwiceKeepsOneRow() = runTest {
        repository.add(goblin)
        repository.add(goblin)

        assertEquals(expected = listOf(goblin), actual = repository.observeAll().first())
    }

    @Test
    fun aMonsterAndASpellWithTheSameIndexAreDifferentFavorites() = runTest {
        val monster = FavoriteModel(kind = FavoriteKind.Monster, index = "wish", name = "Wish Monster")
        val spell = FavoriteModel(kind = FavoriteKind.Spell, index = "wish", name = "Wish", level = 9)
        repository.add(monster)
        repository.add(spell)

        repository.remove(kind = FavoriteKind.Monster, index = "wish")

        assertEquals(expected = listOf(spell), actual = repository.observeAll().first())
    }

    @Test
    fun removingDeletesOnlyThatFavoriteAndObserveIndexesFilters() = runTest {
        repository.add(goblin)
        repository.add(fireball)

        assertEquals(expected = setOf("goblin"), actual = repository.observeIndexes(FavoriteKind.Monster).first())

        repository.remove(kind = FavoriteKind.Monster, index = "goblin")

        assertEquals(expected = listOf(fireball), actual = repository.observeAll().first())
        assertEquals(expected = emptySet(), actual = repository.observeIndexes(FavoriteKind.Monster).first())
    }
}
