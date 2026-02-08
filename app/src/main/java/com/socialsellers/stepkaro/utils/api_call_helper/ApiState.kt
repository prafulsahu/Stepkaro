package com.socialsellers.stepkaro.utils.api_call_helper


sealed class ApiState<T>(
    val data: T? = null,
    val errorMessage: String? = null,
    val code: Int? = null
) {
    class Loading<T> : ApiState<T>()
    class Failure<T>(errorMessage: String, code: Int?) :
        ApiState<T>(errorMessage = errorMessage, code = code)

    class Success<T>(data: T) : ApiState<T>(data = data)
    class Empty<T>() : ApiState<T>()
}