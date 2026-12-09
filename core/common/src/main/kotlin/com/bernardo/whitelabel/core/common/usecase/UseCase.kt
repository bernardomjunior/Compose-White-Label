package com.bernardo.whitelabel.core.common.usecase

import kotlinx.coroutines.flow.Flow

/**
 * Contract for a suspending domain use case taking [P] and returning [R].
 *
 * Use [Unit] as [P] when the use case needs no input; callers can then invoke it as `useCase()`.
 */
fun interface UseCase<in P, out R> {
    suspend operator fun invoke(params: P): R
}

/** Invokes a parameterless [UseCase]. */
suspend operator fun <R> UseCase<Unit, R>.invoke(): R = invoke(Unit)

/**
 * Contract for a reactive domain use case taking [P] and returning a [Flow] of [R].
 *
 * Use [Unit] as [P] when the use case needs no input; callers can then invoke it as `useCase()`.
 */
fun interface FlowUseCase<in P, out R> {
    operator fun invoke(params: P): Flow<R>
}

/** Invokes a parameterless [FlowUseCase]. */
operator fun <R> FlowUseCase<Unit, R>.invoke(): Flow<R> = invoke(Unit)
