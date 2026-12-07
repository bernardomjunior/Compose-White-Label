package com.bernardo.whitelabel.sample.dnd.common.data

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.bernardo.whitelabel.sample.dnd.common.data.db.DndDatabase
import com.bernardo.whitelabel.sample.dnd.common.domain.Favorite
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
import com.bernardo.whitelabel.sample.dnd.common.domain.observeIndexes
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** Runs the real Room database (in memory, bundled SQLite) on the JVM. */
@OptIn(ExperimentalCoroutinesApi::class)
class FavoriteRepositoryImplTest {

    private val database = Room.inMemoryDatabaseBuilder<DndDatabase>()
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(UnconfinedTestDispatcher())
        .build()

    private var clock = 0L
    private val repository = FavoriteRepositoryImpl(dao = database.favoriteDao(), now = { ++clock })

    private val goblin = Favorite(kind = FavoriteKind.Monster, index = "goblin", name = "Goblin")
    private val fireball = Favorite(kind = FavoriteKind.Spell, index = "fireball", name = "Fireball", level = 3)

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
        val monster = Favorite(kind = FavoriteKind.Monster, index = "wish", name = "Wish Monster")
        val spell = Favorite(kind = FavoriteKind.Spell, index = "wish", name = "Wish", level = 9)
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
