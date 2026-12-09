package com.bernardo.whitelabel.sample.dnd.bestiary.data

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterModel
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterSummaryModel
import com.bernardo.whitelabel.sample.dnd.common.data.remote.FakeNetworkClient
import com.bernardo.whitelabel.sample.dnd.common.data.remote.FakeResponse
import com.bernardo.whitelabel.sample.dnd.common.data.remote.TEST_ORIGIN
import com.bernardo.whitelabel.sample.dnd.common.data.remote.testSrdApi
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class MonsterRepositoryImplTest {

    @Test
    fun listIsMappedAndFiltersAreSentAsQueryParams() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok(LIST_JSON) }
        val repository = MonsterRepositoryImpl(testSrdApi(client))

        val result = repository.monsters(query = " gob ", challengeRating = 0.25)

        assertEquals(
            expected = listOf(
                MonsterSummaryModel(index = "goblin", name = "Goblin"),
                MonsterSummaryModel(index = "lion", name = "Lion"),
            ),
            actual = assertIs<DataResult.Success<List<MonsterSummaryModel>>>(result).value,
        )
        val request = client.requests.single()
        assertEquals(expected = "/monsters", actual = request.path)
        assertEquals(
            expected = mapOf("name" to "gob", "challenge_rating" to "0.25"),
            actual = request.queryParams,
        )
    }

    @Test
    fun blankQueryAndNoFilterSendNoParams() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok(LIST_JSON) }

        MonsterRepositoryImpl(testSrdApi(client)).monsters(query = "", challengeRating = 1.0)

        assertEquals(expected = mapOf("challenge_rating" to "1"), actual = client.requests.single().queryParams)
    }

    @Test
    fun detailIsMapped() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok(DETAIL_JSON) }

        val monster = assertIs<DataResult.Success<MonsterModel>>(
            MonsterRepositoryImpl(testSrdApi(client)).monster("lion"),
        ).value

        assertEquals(expected = "/monsters/lion", actual = client.requests.single().path)
        assertEquals(expected = "Lion", actual = monster.name)
        assertEquals(expected = 12, actual = monster.armorClass)
        assertEquals(expected = 1.0, actual = monster.challengeRating)
        assertEquals(expected = 17, actual = monster.abilityScores.strength)
        // The boolean "hover" flag is dropped; numbers become text.
        assertEquals(expected = listOf("walk" to "50 ft.", "fly" to "30 ft."), actual = monster.speeds)
        assertEquals(expected = listOf("passive_perception" to "13"), actual = monster.senses)
        assertEquals(expected = listOf("Pack Tactics"), actual = monster.specialAbilities.map { it.name })
        assertEquals(expected = listOf("Bite"), actual = monster.actions.map { it.name })
    }

    @Test
    fun theImagePathBecomesAFullUrlOnTheApiHost() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok(DETAIL_JSON) }

        val monster = assertIs<DataResult.Success<MonsterModel>>(
            MonsterRepositoryImpl(testSrdApi(client)).monster("lion"),
        ).value

        assertEquals(expected = "$TEST_ORIGIN/api/images/monsters/lion.png", actual = monster.imageUrl)
    }

    @Test
    fun aMonsterWithoutAPictureHasNoImageUrl() = runTest {
        val noImage = DETAIL_JSON.replace(
            oldValue = """"image":"/api/images/monsters/lion.png"""",
            newValue = """"image":null""",
        )
        val client = FakeNetworkClient { FakeResponse.Ok(noImage) }

        val monster = assertIs<DataResult.Success<MonsterModel>>(
            MonsterRepositoryImpl(testSrdApi(client)).monster("lion"),
        ).value

        assertNull(monster.imageUrl)
    }

    @Test
    fun failuresAreMappedToDataErrors() = runTest {
        val notFound = MonsterRepositoryImpl(testSrdApi(FakeNetworkClient { FakeResponse.Status(404) }))
        val serverError = MonsterRepositoryImpl(testSrdApi(FakeNetworkClient { FakeResponse.Status(500) }))
        val timeout = MonsterRepositoryImpl(testSrdApi(FakeNetworkClient { FakeResponse.Timeout }))

        assertEquals(
            expected = DataError.NotFound,
            actual = assertIs<DataResult.Failure<DataError>>(notFound.monster("x")).error,
        )
        assertEquals(
            expected = DataError.Unexpected,
            actual = assertIs<DataResult.Failure<DataError>>(
                serverError.monsters(query = "", challengeRating = null),
            ).error,
        )
        assertEquals(
            expected = DataError.Network,
            actual = assertIs<DataResult.Failure<DataError>>(
                timeout.monsters(query = "", challengeRating = null),
            ).error,
        )
    }

    private companion object {
        val LIST_JSON = """
            {"count":2,"results":[
              {"index":"goblin","name":"Goblin","url":"/api/2014/monsters/goblin"},
              {"index":"lion","name":"Lion","url":"/api/2014/monsters/lion"}
            ]}
        """.trimIndent()

        val DETAIL_JSON = """
            {"index":"lion","name":"Lion","size":"Large","type":"beast","alignment":"unaligned",
             "armor_class":[{"type":"dex","value":12}],"hit_points":26,"hit_dice":"4d10",
             "speed":{"walk":"50 ft.","fly":"30 ft.","hover":true},
             "strength":17,"dexterity":15,"constitution":13,"intelligence":3,"wisdom":12,"charisma":8,
             "senses":{"passive_perception":13},"languages":"","challenge_rating":1,"xp":200,
             "special_abilities":[{"name":"Pack Tactics","desc":"Advantage.","damage":[]}],
             "actions":[{"name":"Bite","desc":"Melee Weapon Attack.","attack_bonus":5}],
             "image":"/api/images/monsters/lion.png"}
        """.trimIndent()
    }
}
