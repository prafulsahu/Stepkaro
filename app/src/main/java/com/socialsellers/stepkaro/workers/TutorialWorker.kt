package com.socialsellers.stepkaro.workers

import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.models.tutorials.TutorialResponse


class TutorialWorker(val token: String) {
    private val api = ApiInstance.get()

    suspend fun getList(): TutorialResponse? {
        val call = api.tutorials(token)
        if (call.isSuccessful) {
            return call.body()
        }
        return null
    }

}