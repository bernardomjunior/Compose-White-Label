package com.bernardo.whitelabel.core.network

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class PackagedMockFileSourceTest {

    private val resources = mapOf(
        "files/mocks/index.json" to """["a.json", "users/get-user.json"]""",
        "files/mocks/a.json" to """{"a":1}""",
        "files/mocks/users/get-user.json" to """{"name":"Jane"}""",
    )

    private val requested = mutableListOf<String>()

    private val source = packagedMockFileSource { path ->
        requested += path
        resources.getValue(path).encodeToByteArray()
    }

    @Test
    fun listsTheFilesFromTheGeneratedIndex() = runTest {
        assertEquals(expected = listOf("a.json", "users/get-user.json"), actual = source.listMockFiles())
        assertEquals(expected = listOf("files/mocks/index.json"), actual = requested)
    }

    @Test
    fun readsFilesRelativeToTheMocksFolder() = runTest {
        assertEquals(expected = """{"name":"Jane"}""", actual = source.read("users/get-user.json"))
        assertEquals(expected = listOf("files/mocks/users/get-user.json"), actual = requested)
    }
}
