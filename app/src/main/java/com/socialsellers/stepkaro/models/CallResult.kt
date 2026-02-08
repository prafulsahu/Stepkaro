package com.socialsellers.stepkaro.models

import android.app.Activity
import com.socialsellers.stepkaro.utils.MyUtils

class CallResult<T>(
    val status: Boolean, val code: Int, val data: T? = null, val errorMessage: String? = null
) {

    fun handleError(activity: Activity, callResult: CallResult<T>) {

        if (callResult.status) {
            return
        }

        val msg = when (code) {
            400 -> {
                "Bad Request / Missing Fields"
            }

            401 -> {
                //Not allowed
                "Unauthorized"
            }

            403 -> {
                //Take to Login
                "Forbidden"
            }

            404 -> {
                "Not Found"
            }

            408 -> {
                "Request Time Out"
            }

            413 -> {
                //Size issue
                "Payload Too Large"
            }

            429 -> {
                "Too Many Requests"
            }

            500 -> {
                //Take to Server Down
                "Server Issue"
            }

            else -> {
                "Unknown Error Occurred"
            }


        }


        MyUtils.toastError(activity.applicationContext, msg)

        return
    }


}