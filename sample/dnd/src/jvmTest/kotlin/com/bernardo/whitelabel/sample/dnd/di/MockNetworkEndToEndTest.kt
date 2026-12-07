package com.bernardo.whitelabel.sample.dnd.di

import com.bernardo.whitelabel.core.brand.BrandConfig
import com.bernardo.whitelabel.core.network.NetworkClient
import com.bernardo.whitelabel.core.network.NetworkMode
import com.bernardo.whitelabel.core.network.NetworkResult
import com.bernardo.whitelabel.core.network.get
import kotlinx.coroutines.test.runTest
import org.koin.core.context.stopKoin
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * Runs the real flow (`initKoin`, mock engine, packaged sample mock files) on the JVM.
 *
 * The mock code and the mock files are part of the build only when `USE_MOCK_NETWORK=true`, so the
 * tests that need them do nothing otherwise. Run them with `USE_MOCK_NETWORK=true ./gradlew :sample:dnd:jvmTest`.
 */
class MockNetworkEndToEndTest {

    private val mockBuild = NetworkMode.USE_MOCK_NETWORK

    @AfterTest
    fun tearDown() = stopKoin()

    /** The started app's client, with the brand's API base URL every call has to name. */
    private class Api(private val client: NetworkClient, private val baseUrl: String) {
        suspend fun get(path: String, query: Map<String, String> = emptyMap()): NetworkResult<String> =
            client.get<String>(baseUrl = baseUrl, path = path, queryParams = query)
    }

    private fun api(): Api {
        val koin = initKoin().koin
        return Api(client = koin.get(), baseUrl = koin.get<BrandConfig>().apiBaseUrl)
    }

    @Test
    fun networkModeFollowsTheBuildEnvironment() {
        val requested = System.getenv("USE_MOCK_NETWORK").orEmpty().trim().equals(other = "true", ignoreCase = true)

        assertEquals(expected = requested, actual = NetworkMode.USE_MOCK_NETWORK)
    }

    @Test
    fun requestsWithoutAMockGetTheDefaultError() = runTest {
        if (!mockBuild) return@runTest

        val failure = assertIs<NetworkResult.Failure.Http>(api().get("/magic-items"))

        assertEquals(expected = 501, actual = failure.statusCode)
        assertTrue("Mock not available" in failure.body.orEmpty())
    }

    @Test
    fun dndMonsterListAndFilteredList() = runTest {
        if (!mockBuild) return@runTest
        val api = api()

        val all = assertIs<NetworkResult.Success<String>>(api.get("/monsters")).data
        val cr1 = assertIs<NetworkResult.Success<String>>(
            api.get(path = "/monsters", query = mapOf("challenge_rating" to "1")),
        ).data

        assertTrue("goblin" in all && "unknown-horror" in all)
        assertTrue("lion" in cr1 && "goblin" !in cr1)
    }

    @Test
    fun dndSpellListsAndDetails() = runTest {
        if (!mockBuild) return@runTest
        val api = api()

        val all = assertIs<NetworkResult.Success<String>>(api.get("/spells")).data
        val level3 = assertIs<NetworkResult.Success<String>>(
            api.get(path = "/spells", query = mapOf("level" to "3")),
        ).data

        assertTrue("fire-bolt" in all && "forgotten-spell" in all)
        assertTrue("fireball" in level3 && "fire-bolt" !in level3)
        assertTrue("bat guano" in assertIs<NetworkResult.Success<String>>(api.get("/spells/fireball")).data)
        assertTrue("cantrip" !in assertIs<NetworkResult.Success<String>>(api.get("/spells/fire-bolt")).data)
        assertEquals(
            expected = 404,
            actual = assertIs<NetworkResult.Failure.Http>(api.get("/spells/forgotten-spell")).statusCode,
        )
    }

    @Test
    fun dndReferenceListsAndDetailsForEveryKind() = runTest {
        if (!mockBuild) return@runTest
        val api = api()

        suspend fun body(path: String) = assertIs<NetworkResult.Success<String>>(api.get(path)).data

        assertTrue("wizard" in body("/classes") && "Spellbook" in body("/classes/wizard"))
        assertTrue("halfling" in body("/races") && "Fey Ancestry" in body("/races/elf"))
        assertTrue("shield" in body("/equipment") && "two_handed_damage" in body("/equipment/longsword"))
        assertTrue("prone" in body("/conditions") && "can't see" in body("/conditions/blinded"))
        assertTrue("traps" in body("/rules") && "between-adventures" in body("/rules/adventuring"))
        assertTrue("**minutes**" in body("/rules/time"))
        val missing = listOf("/classes/bard", "/races/dwarf", "/equipment/dagger", "/conditions/prone", "/rules/traps")
        missing.forEach { path ->
            assertEquals(
                expected = 404,
                actual = assertIs<NetworkResult.Failure.Http>(api.get(path)).statusCode,
                message = path,
            )
        }
    }

    @Test
    fun dndCharacterBuilderOptions() = runTest {
        if (!mockBuild) return@runTest
        val api = api()

        suspend fun body(path: String) = assertIs<NetworkResult.Success<String>>(api.get(path)).data

        assertTrue("acolyte" in body("/backgrounds"))
        assertTrue("skill-religion" in body("/backgrounds/acolyte"))
        assertTrue("skill-investigation" in body("/classes/wizard"))
        assertTrue("ability_bonuses" in body("/races/elf"))
        assertEquals(
            expected = 404,
            actual = assertIs<NetworkResult.Failure.Http>(api.get("/backgrounds/sage")).statusCode,
        )
    }

    @Test
    fun dndMonsterDetailsNotFoundAndTimeout() = runTest {
        if (!mockBuild) return@runTest
        val api = api()

        assertTrue("Pack Tactics" in assertIs<NetworkResult.Success<String>>(api.get("/monsters/lion")).data)
        assertTrue("goblinoid" in assertIs<NetworkResult.Success<String>>(api.get("/monsters/goblin")).data)
        assertEquals(
            expected = 404,
            actual = assertIs<NetworkResult.Failure.Http>(api.get("/monsters/unknown-horror")).statusCode,
        )
        assertIs<NetworkResult.Failure.Timeout>(api.get("/monsters/tarrasque"))
    }
}
