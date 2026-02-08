package com.socialsellers.stepkaro.workers

import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.models.pincode.PostOffice

class PostalPinCode {

    suspend fun get(pincode:String): List<PostOffice>? {
        val api = ApiInstance.getPostal()
        val call = api.getPostalInfo(pincode)
        if (call.isSuccessful){
            if (call.code() == 200){
                val body =call.body()
                if (body?.get(0)?.Status == "Success"){
                    return body[0].PostOffice
                }
            }
        }
        return null
    }
}