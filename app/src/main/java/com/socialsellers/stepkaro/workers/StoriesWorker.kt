package com.socialsellers.stepkaro.workers

import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.models.stories.Stories

class StoriesWorker {
    val api = ApiInstance.get()
    suspend fun getStories(token: String): Stories? {
        val call = api.getStories(token)
        if (call.isSuccessful) {
            if (call.code() == 200) return call.body()
        }
        return null
    }
}