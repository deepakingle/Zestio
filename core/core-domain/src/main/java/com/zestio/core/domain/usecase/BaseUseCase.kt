package com.zestio.core.domain.usecase

/**
 * Base abstract class for use cases (Interactors) in the domain layer.
 *
 * @param P Type of the input parameters.
 * @param R Type of the return value.
 */
abstract class BaseUseCase<in P, out R> {

    /**
     * Executes the use case logic.
     *
     * @param params Input parameters required for execution.
     * @return The result of the use case execution.
     */
    abstract suspend fun execute(params: P): R

    /**
     * Allows the use case to be invoked as a function.
     *
     * Example: `val result = myUseCase(params)`
     */
    suspend operator fun invoke(params: P): R = execute(params)
}

/**
 * A use case variant for cases with no input parameters.
 *
 * @param R Type of the return value.
 */
abstract class NoParamUseCase<out R> {

    abstract suspend fun execute(): R

    suspend operator fun invoke(): R = execute()
}
