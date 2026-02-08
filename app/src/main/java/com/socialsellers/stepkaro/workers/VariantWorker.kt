package com.socialsellers.stepkaro.workers

import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.models.variant.one.VariantInfoOneResponse

class VariantWorker {

    suspend fun getOneVariantInfo(id:Int): VariantInfoOneResponse? {
        val api = ApiInstance.get()
        val call = api.getVariantInfo(id)
        if (call.isSuccessful){
            if (call.code() == 200){
                return call.body()
            }
        }
        return null
    }

}