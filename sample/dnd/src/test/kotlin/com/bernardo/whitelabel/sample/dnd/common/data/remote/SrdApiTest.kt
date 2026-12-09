package com.bernardo.whitelabel.sample.dnd.common.data.remote

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.DndCacheConfig
import com.bernardo.whitelabel.sample.dnd.common.data.cache.CachedResponseEntity
import com.bernardo.whitelabel.sample.dnd.common.data.cache.OfflineTracker
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours

@Serializable
private data class Thing(val name: String)

class SrdApiTest {

    private val day = 24.hours.inWholeMilliseconds
    private var clock = 1_000L
    private val cache = FakeCachedResponseDao()
    private val offline = OfflineTracker()

    private fun api(client: FakeNetworkClient, config: DndCacheConfig = DndCacheConfig()) =
        testSrdApi(client = client, cache = cache, offline = offline, config = config, now = { clock })

    private suspend fun SrdApi.thing(): DataResult<Thing, DataError> = get<Thing>(
        path = "/things/a",
        query = mapOf(
            "b" to "2",
            "a" to "1",
        ),
    )

    private val key = "/things/a?a=1&b=2"

    private fun cached(body: String) = CachedResponseEntity(cacheKey = key, body = body, fetchedAt = clock)

    private fun DataResult<Thing, DataError>.value() = assertIs<DataResult.Success<Thing>>(this).value

    private fun DataResult<Thing, DataError>.error() = assertIs<DataResult.Failure<DataError>>(this).error

    @Test
    fun aSuccessIsReturnedAndCachedUnderAKeyWithSortedQuery() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok("""{"name":"first"}""") }

        val result = api(client).thing()

        assertEquals(expected = Thing("first"), actual = result.value())
        assertEquals(expected = """{"name":"first"}""", actual = cache.entries.getValue(key).body)
        assertEquals(expected = clock, actual = cache.entries.getValue(key).fetchedAt)
        assertFalse(offline.isOffline.value)
    }

    @Test
    fun aFreshCacheEntryIsUsedWithoutTheNetwork() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok("""{"name":"network"}""") }
        cache.entries[key] = cached("""{"name":"cached"}""")
        clock += day - 1

        val result = api(client).thing()

        assertEquals(expected = Thing("cached"), actual = result.value())
        assertEquals(expected = 0, actual = client.requests.size)
    }

    @Test
    fun aStaleEntryIsRefreshedFromTheNetwork() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok("""{"name":"network"}""") }
        cache.entries[key] = cached("""{"name":"cached"}""")
        clock += 8 * day

        val result = api(client).thing()

        assertEquals(expected = Thing("network"), actual = result.value())
        assertEquals(expected = clock, actual = cache.entries.getValue(key).fetchedAt)
    }

    @Test
    fun withoutConnectionAStaleEntryIsServedAndTheAppIsOffline() = runTest {
        val client = FakeNetworkClient { FakeResponse.Timeout }
        cache.entries[key] = cached("""{"name":"cached"}""")
        clock += 30 * day

        val result = api(client).thing()

        assertEquals(expected = Thing("cached"), actual = result.value())
        assertTrue(offline.isOffline.value)
    }

    @Test
    fun withoutConnectionAndNoCacheItFailsWithNetworkAndIsOffline() = runTest {
        val result = api(FakeNetworkClient { FakeResponse.Timeout }).thing()

        assertEquals(expected = DataError.Network, actual = result.error())
        assertTrue(offline.isOffline.value)
    }

    @Test
    fun theNextSuccessClearsTheOfflineFlag() = runTest {
        var online = false
        val client = FakeNetworkClient { if (online) FakeResponse.Ok("""{"name":"x"}""") else FakeResponse.Timeout }
        val api = api(client)

        api.thing()
        assertTrue(offline.isOffline.value)
        online = true
        api.thing()

        assertFalse(offline.isOffline.value)
    }

    @Test
    fun aServerErrorFallsBackToTheStaleEntryButIsNotOffline() = runTest {
        val client = FakeNetworkClient { FakeResponse.Status(503) }
        cache.entries[key] = cached("""{"name":"cached"}""")
        clock += 30 * day

        val result = api(client).thing()

        assertEquals(expected = Thing("cached"), actual = result.value())
        assertFalse(offline.isOffline.value)
    }

    @Test
    fun a404IsFinalAndNeverReplacedByCachedData() = runTest {
        val client = FakeNetworkClient { FakeResponse.Status(404) }
        cache.entries[key] = cached("""{"name":"cached"}""")
        clock += 30 * day

        val result = api(client).thing()

        assertEquals(expected = DataError.NotFound, actual = result.error())
        assertFalse(offline.isOffline.value)
    }

    @Test
    fun anUnreadableResponseFailsAndIsNotCached() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok("""{"unexpected":true}""") }

        val result = api(client).thing()

        assertEquals(expected = DataError.Unexpected, actual = result.error())
        assertEquals(expected = emptyMap(), actual = cache.entries)
    }

    @Test
    fun anUnreadableCacheEntryIsIgnoredAndReplaced() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok("""{"name":"network"}""") }
        cache.entries[key] = cached("not json")

        val result = api(client).thing()

        assertEquals(expected = Thing("network"), actual = result.value())
        assertEquals(expected = """{"name":"network"}""", actual = cache.entries.getValue(key).body)
    }

    @Test
    fun whenCachingIsOffNothingIsReadOrWritten() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok("""{"name":"network"}""") }
        cache.entries[key] = cached("""{"name":"cached"}""")

        val result = api(client = client, config = DndCacheConfig(enabled = false)).thing()

        assertEquals(expected = Thing("network"), actual = result.value())
        assertEquals(expected = 0, actual = cache.reads)
        assertEquals(expected = """{"name":"cached"}""", actual = cache.entries.getValue(key).body)
    }

    @Test
    fun cacheKeysAndOriginsAreStable() {
        assertEquals(expected = "/monsters", actual = cacheKey(path = "/monsters", query = emptyMap()))
        assertEquals(
            expected = "/monsters?a=1&b=2",
            actual = cacheKey(path = "/monsters", query = mapOf("b" to "2", "a" to "1")),
        )
        assertEquals(expected = "https://www.dnd5eapi.co", actual = originOf("https://www.dnd5eapi.co/api/2014"))
        assertEquals(expected = "https://host:8080", actual = originOf("https://host:8080/v1/"))
        assertEquals(expected = "https://host", actual = originOf("https://host"))
        assertEquals(expected = "1", actual = 1.0.toQueryValue())
        assertEquals(expected = "0.25", actual = 0.25.toQueryValue())
    }
}
