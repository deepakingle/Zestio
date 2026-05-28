package com.zestio.core.data.network

sealed class NetworkResult<out T> {

    data class Success<out T>(val data: T) : NetworkResult<T>()

    data class Error(
        val code: Int,
        val message: String
    ) : NetworkResult<Nothing>()

    data class Exception(
        val e: Throwable
    ) : NetworkResult<Nothing>()

    val isSuccess: Boolean get() = this is Success
    val isError: Boolean get() = this is Error
    val isException: Boolean get() = this is Exception

    fun getOrNull(): T? = if (this is Success) data else null

    fun exceptionOrNull(): Throwable? = if (this is Exception) e else null

    fun <R> map(transform: (T) -> R): NetworkResult<R> = when (this) {
        is Success -> Success(transform(data))
        is Error -> this
        is Exception -> this
    }

    suspend fun <R> mapSuspend(transform: suspend (T) -> R): NetworkResult<R> = when (this) {
        is Success -> Success(transform(data))
        is Error -> this
        is Exception -> this
    }

    fun onSuccess(action: (T) -> Unit): NetworkResult<T> {
        if (this is Success) action(data)
        return this
    }

    fun onError(action: (code: Int, message: String) -> Unit): NetworkResult<T> {
        if (this is Error) action(code, message)
        return this
    }

    fun onException(action: (Throwable) -> Unit): NetworkResult<T> {
        if (this is Exception) action(e)
        return this
    }
}

suspend fun <T> safeApiCall(apiCall: suspend () -> T): NetworkResult<T> {
    return try {
        NetworkResult.Success(apiCall())
    } catch (e: retrofit2.HttpException) {
        NetworkResult.Error(
            code = e.code(),
            message = e.message() ?: "Unknown HTTP error"
        )
    } catch (e: java.io.IOException) {
        NetworkResult.Exception(e)
    } catch (e: Throwable) {
        NetworkResult.Exception(e)
    }
}
