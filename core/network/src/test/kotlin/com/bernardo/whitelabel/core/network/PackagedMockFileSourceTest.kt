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
        assertEquals(listOf("a.json", "users/get-user.json"), source.listMockFiles())
        assertEquals(listOf("files/mocks/index.json"), requested)
    }

    @Test
    fun readsFilesRelativeToTheMocksFolder() = runTest {
        assertEquals("""{"name":"Jane"}""", source.read("users/get-user.json"))
        assertEquals(listOf("files/mocks/users/get-user.json"), requested)
    }
}
