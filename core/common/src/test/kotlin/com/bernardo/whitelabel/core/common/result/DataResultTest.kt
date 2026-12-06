package com.bernardo.whitelabel.core.common.result

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DataResultTest {

    private val success: DataResult<Int, String> = DataResult.Success(2)
    private val failure: DataResult<Int, String> = DataResult.Failure("boom")

    @Test
    fun successAndFailureFlags() {
        assertTrue(success.isSuccess)
        assertFalse(success.isFailure)
        assertTrue(failure.isFailure)
        assertFalse(failure.isSuccess)
    }

    @Test
    fun getOrNullAndErrorOrNull() {
        assertEquals(expected = 2, actual = success.getOrNull())
        assertNull(success.errorOrNull())
        assertNull(failure.getOrNull())
        assertEquals(expected = "boom", actual = failure.errorOrNull())
    }

    @Test
    fun getOrElseUsesFallbackOnlyOnFailure() {
        assertEquals(expected = 2, actual = success.getOrElse { -1 })
        assertEquals(expected = 4, actual = failure.getOrElse { it.length })
    }

    @Test
    fun mapTransformsOnlySuccess() {
        assertEquals(expected = DataResult.Success(4), actual = success.map { it * 2 })
        assertEquals(expected = failure, actual = failure.map { it * 2 })
    }

    @Test
    fun mapErrorTransformsOnlyFailure() {
        val mappedSuccess: DataResult<Int, Int> = success.mapError { it.length }
        val mappedFailure: DataResult<Int, Int> = failure.mapError { it.length }

        assertEquals(expected = DataResult.Success(2), actual = mappedSuccess)
        assertEquals(expected = DataResult.Failure(4), actual = mappedFailure)
    }

    @Test
    fun flatMapChainsAndShortCircuits() {
        val chained: DataResult<String, String> = success.flatMap { DataResult.Success(it.toString()) }
        val failedInChain: DataResult<String, String> = success.flatMap { DataResult.Failure("second") }
        val shortCircuited: DataResult<String, String> = failure.flatMap { DataResult.Success(it.toString()) }

        assertEquals(expected = DataResult.Success("2"), actual = chained)
        assertEquals(expected = DataResult.Failure("second"), actual = failedInChain)
        assertEquals(expected = DataResult.Failure("boom"), actual = shortCircuited)
    }

    @Test
    fun foldPicksTheRightBranch() {
        assertEquals(expected = "ok 2", actual = success.fold(onSuccess = { "ok $it" }, onFailure = { "ko $it" }))
        assertEquals(expected = "ko boom", actual = failure.fold(onSuccess = { "ok $it" }, onFailure = { "ko $it" }))
    }

    @Test
    fun onSuccessAndOnFailureRunOnlyForTheirCase() {
        val calls = mutableListOf<String>()

        success.onSuccess { calls += "success $it" }.onFailure { calls += "failure $it" }
        failure.onSuccess { calls += "success $it" }.onFailure { calls += "failure $it" }

        assertEquals(expected = listOf("success 2", "failure boom"), actual = calls)
    }
}
