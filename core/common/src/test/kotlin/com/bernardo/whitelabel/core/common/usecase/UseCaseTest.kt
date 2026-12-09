package com.bernardo.whitelabel.core.common.usecase

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class UseCaseTest {

    @Test
    fun invokesSuspendingUseCaseWithParam() = runTest {
        val doubleNumber = UseCase<Int, Int> { value -> value * 2 }

        assertEquals(expected = 10, actual = doubleNumber(5))
    }

    @Test
    fun invokesParameterlessSuspendingUseCase() = runTest {
        val answer = UseCase<Unit, Int> { 42 }

        assertEquals(expected = 42, actual = answer())
    }

    @Test
    fun invokesFlowUseCaseWithParam() = runTest {
        val emitGreeting = FlowUseCase<String, String> { name -> flowOf("Hello, $name") }

        assertEquals(expected = "Hello, Aria", actual = emitGreeting("Aria").first())
    }

    @Test
    fun invokesParameterlessFlowUseCase() = runTest {
        val observeFlag = FlowUseCase<Unit, Boolean> { flowOf(true) }

        assertEquals(expected = true, actual = observeFlag().first())
    }
}
