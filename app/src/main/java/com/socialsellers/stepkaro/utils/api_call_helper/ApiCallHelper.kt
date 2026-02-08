package com.socialsellers.stepkaro.utils.api_call_helper

import com.google.gson.Gson
import com.socialsellers.stepkaro.models.ErrorResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class ApiCallHelper() {
    suspend fun <T> apiCall(api: suspend () -> Response<T>): ApiState<T> {
        return withContext(Dispatchers.IO) {

            try {
                val response: Response<T> = api()
                if (response.isSuccessful) {
                    ApiState.Success(data = response.body()!!)
                } else {
                    ApiState.Failure(
                        errorMessage = convertErrorBody(response.errorBody())?.error?.message
                            ?: "Something went wrong", code = response.code()
                    )
                }
            } catch (e: HttpException) {
//                e.printStackTrace()
                ApiState.Failure(
                    errorMessage = e.message() ?: "Something went wrong on our end", code = e.code()
                )
            } catch (e: IOException) {
                e.printStackTrace()
                ApiState.Failure(errorMessage = "Please Check Your inter net Connection", 111)
            } catch (e: Exception) {
//                e.stackTraceToString()
                ApiState.Failure(errorMessage = e.toString(), code = 101)
            }
        }
    }

    private fun convertErrorBody(errorBody: ResponseBody?): ErrorResponse? {
        return try {
            errorBody?.source()?.let {
                val adapter = Gson().getAdapter(ErrorResponse::class.java)
                adapter.fromJson(errorBody.charStream())
            }
        } catch (exception: Exception) {
            null
        }
    }
}