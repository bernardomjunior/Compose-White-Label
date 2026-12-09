package com.bernardo.whitelabel.sample.dnd.spellbook.data

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.common.data.remote.FakeNetworkClient
import com.bernardo.whitelabel.sample.dnd.common.data.remote.FakeResponse
import com.bernardo.whitelabel.sample.dnd.common.data.remote.testSrdApi
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellModel
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellSchool
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellSummaryModel
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class SpellRepositoryImplTest {

    @Test
    fun listIsMappedAndFiltersAreSentAsQueryParams() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok(LIST_JSON) }

        val result = SpellRepositoryImpl(testSrdApi(client))
            .spells(query = " fire ", level = 3, school = SpellSchool.Evocation)

        assertEquals(
            expected = listOf(
                SpellSummaryModel(index = "fire-bolt", name = "Fire Bolt", level = 0),
                SpellSummaryModel(index = "fireball", name = "Fireball", level = 3),
            ),
            actual = assertIs<DataResult.Success<List<SpellSummaryModel>>>(result).value,
        )
        val request = client.requests.single()
        assertEquals(expected = "/spells", actual = request.path)
        assertEquals(
            expected = mapOf("name" to "fire", "level" to "3", "school" to "evocation"),
            actual = request.queryParams,
        )
    }

    @Test
    fun levelZeroIsAFilterAndNoFiltersSendNoParams() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok(LIST_JSON) }
        val repository = SpellRepositoryImpl(testSrdApi(client))

        repository.spells(query = "", level = 0, school = null)
        repository.spells(query = "", level = null, school = null)

        assertEquals(expected = mapOf("level" to "0"), actual = client.requests[0].queryParams)
        assertEquals(expected = emptyMap(), actual = client.requests[1].queryParams)
    }

    @Test
    fun detailIsMapped() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok(DETAIL_JSON) }

        val result = SpellRepositoryImpl(testSrdApi(client)).spell("fireball")

        val spell: SpellModel = assertIs<DataResult.Success<SpellModel>>(result).value
        assertEquals(expected = "/spells/fireball", actual = client.requests.single().path)
        assertEquals(expected = "Fireball", actual = spell.name)
        assertEquals(expected = 3, actual = spell.level)
        assertEquals(expected = "Evocation", actual = spell.school)
        assertEquals(expected = "1 action", actual = spell.castingTime)
        assertEquals(expected = listOf("V", "S", "M"), actual = spell.components)
        assertEquals(expected = "A tiny ball of bat guano and sulfur.", actual = spell.material)
        assertEquals(expected = 2, actual = spell.description.size)
        assertEquals(expected = 1, actual = spell.higherLevel.size)
        assertEquals(expected = listOf("Sorcerer", "Wizard"), actual = spell.classes)
    }

    @Test
    fun cantripWithoutMaterialOrHigherLevel() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok(CANTRIP_JSON) }

        val spell = assertIs<DataResult.Success<SpellModel>>(
            SpellRepositoryImpl(testSrdApi(client)).spell("fire-bolt"),
        ).value

        assertEquals(expected = 0, actual = spell.level)
        assertNull(spell.material)
        assertEquals(expected = emptyList(), actual = spell.higherLevel)
    }

    @Test
    fun failuresAreMappedToDataErrors() = runTest {
        val notFound = SpellRepositoryImpl(testSrdApi(FakeNetworkClient { FakeResponse.Status(404) }))
        val timeout = SpellRepositoryImpl(testSrdApi(FakeNetworkClient { FakeResponse.Timeout }))

        assertEquals(
            expected = DataError.NotFound,
            actual = assertIs<DataResult.Failure<DataError>>(notFound.spell("x")).error,
        )
        assertEquals(
            expected = DataError.Network,
            actual = assertIs<DataResult.Failure<DataError>>(
                timeout.spells(query = "", level = null, school = null),
            ).error,
        )
    }

    private companion object {
        val LIST_JSON = """
            {"count":2,"results":[
              {"index":"fire-bolt","name":"Fire Bolt","level":0,"url":"/api/2014/spells/fire-bolt"},
              {"index":"fireball","name":"Fireball","level":3,"url":"/api/2014/spells/fireball"}
            ]}
        """.trimIndent()

        val DETAIL_JSON = """
            {"index":"fireball","name":"Fireball",
             "desc":["First paragraph.","Second paragraph."],
             "higher_level":["More damage."],
             "range":"150 feet","components":["V","S","M"],"material":"A tiny ball of bat guano and sulfur.",
             "ritual":false,"duration":"Instantaneous","concentration":false,"casting_time":"1 action","level":3,
             "damage":{"damage_type":{"index":"fire","name":"Fire"}},
             "school":{"index":"evocation","name":"Evocation","url":"/api/2014/magic-schools/evocation"},
             "classes":[{"index":"sorcerer","name":"Sorcerer"},{"index":"wizard","name":"Wizard"}]}
        """.trimIndent()

        val CANTRIP_JSON = """
            {"higher_level":[],"index":"fire-bolt","name":"Fire Bolt","desc":["Hurl fire."],
             "range":"120 feet","components":["V","S"],"ritual":false,"duration":"Instantaneous",
             "concentration":false,"casting_time":"1 action","level":0,
             "school":{"index":"evocation","name":"Evocation"},"classes":[]}
        """.trimIndent()
    }
}
