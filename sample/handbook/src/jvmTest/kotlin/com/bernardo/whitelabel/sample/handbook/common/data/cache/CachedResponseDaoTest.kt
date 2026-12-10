package com.bernardo.whitelabel.sample.handbook.common.data.cache

import com.bernardo.whitelabel.sample.handbook.common.data.storage.inMemoryHandbookDatabase
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Runs the real Room database (in memory, bundled SQLite) on the JVM. */
class CachedResponseDaoTest {

    private val database = inMemoryHandbookDatabase()

    private val dao = database.cachedResponseDao()

    @AfterTest
    fun tearDown() = database.close()

    @Test
    fun anUnknownKeyHasNoEntry() = runTest {
        assertNull(dao.get("/tracks"))
    }

    @Test
    fun anEntryIsStoredAndReadBack() = runTest {
        val entry = CachedResponseEntity(
            cacheKey = "/lessons/kotlin-null-safety",
            body = """{"id":"kotlin-null-safety"}""",
            fetchedAt = 42,
        )

        dao.put(entry)

        assertEquals(expected = entry, actual = dao.get("/lessons/kotlin-null-safety"))
    }

    @Test
    fun puttingTheSameKeyAgainReplacesTheEntry() = runTest {
        dao.put(CachedResponseEntity(cacheKey = "/tracks", body = "old", fetchedAt = 1))
        dao.put(CachedResponseEntity(cacheKey = "/tracks", body = "new", fetchedAt = 2))

        assertEquals(
            expected = CachedResponseEntity(cacheKey = "/tracks", body = "new", fetchedAt = 2),
            actual = dao.get("/tracks"),
        )
    }

    @Test
    fun clearRemovesEverything() = runTest {
        dao.put(CachedResponseEntity(cacheKey = "/tracks", body = "1", fetchedAt = 1))
        dao.put(CachedResponseEntity(cacheKey = "/lessons", body = "2", fetchedAt = 1))

        dao.clear()

        assertNull(dao.get("/tracks"))
        assertNull(dao.get("/lessons"))
    }
}
