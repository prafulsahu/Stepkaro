package com.socialsellers.stepkaro.workers

import com.socialsellers.stepkaro.Temp
import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.models.global.GlobalResponse
import com.socialsellers.stepkaro.models.global_brand.GlobalBrand

class GlobalWorker(val token: String? = null) {

    val api = ApiInstance.get()

    suspend fun getGlobalData(): GlobalResponse? {
        val call = api.getGlobalInfo()
        if (call.isSuccessful) {
            if (call.code() == 200) {
                if (call.body() != null) {
                    return call.body()
                }
            }
        }
        return null
    }


    suspend fun getBrand(): GlobalBrand? {
        val call = api.globalBrand()
        if (call.isSuccessful) {
            Temp.brandInfo = call.body()
            return call.body()
        } else {
            return null
        }
    }
}