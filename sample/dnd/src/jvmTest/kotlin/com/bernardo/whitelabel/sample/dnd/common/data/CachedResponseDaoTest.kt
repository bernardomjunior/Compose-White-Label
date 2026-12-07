package com.bernardo.whitelabel.sample.dnd.common.data

import com.bernardo.whitelabel.sample.dnd.common.data.cache.CachedResponseEntity
import com.bernardo.whitelabel.sample.dnd.common.data.db.inMemoryDndDatabase
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Runs the real Room database (in memory, bundled SQLite) on the JVM. */
class CachedResponseDaoTest {

    private val database = inMemoryDndDatabase()

    private val dao = database.cachedResponseDao()

    @AfterTest
    fun tearDown() = database.close()

    @Test
    fun anUnknownKeyHasNoEntry() = runTest {
        assertNull(dao.get("/monsters"))
    }

    @Test
    fun anEntryIsStoredAndReadBack() = runTest {
        val entry = CachedResponseEntity(
            cacheKey = "/monsters?name=gob",
            body = """{"count":0,"results":[]}""",
            fetchedAt = 42,
        )

        dao.put(entry)

        assertEquals(expected = entry, actual = dao.get("/monsters?name=gob"))
    }

    @Test
    fun puttingTheSameKeyAgainReplacesTheEntry() = runTest {
        dao.put(CachedResponseEntity(cacheKey = "/monsters", body = "old", fetchedAt = 1))
        dao.put(CachedResponseEntity(cacheKey = "/monsters", body = "new", fetchedAt = 2))

        assertEquals(
            expected = CachedResponseEntity(cacheKey = "/monsters", body = "new", fetchedAt = 2),
            actual = dao.get("/monsters"),
        )
    }

    @Test
    fun clearRemovesEverything() = runTest {
        dao.put(CachedResponseEntity(cacheKey = "/a", body = "1", fetchedAt = 1))
        dao.put(CachedResponseEntity(cacheKey = "/b", body = "2", fetchedAt = 1))

        dao.clear()

        assertNull(dao.get("/a"))
        assertNull(dao.get("/b"))
    }
}
