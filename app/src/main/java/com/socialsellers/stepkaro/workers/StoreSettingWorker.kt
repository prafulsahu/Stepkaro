package com.socialsellers.stepkaro.workers

import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.models.store_setting.StoreSettingResponse

class StoreSettingWorker {

    val api = ApiInstance.get()

    suspend fun get(): StoreSettingResponse? {
        val call = api.storeSetting()
        if (call.isSuccessful) {
            return call.body()
        }
        return null
    }

}