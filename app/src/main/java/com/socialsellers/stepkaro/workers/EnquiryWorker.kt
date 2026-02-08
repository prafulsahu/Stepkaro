package com.socialsellers.stepkaro.workers

import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.models.lead.EnquiryRequest

class EnquiryWorker(val token: String) {

    val api = ApiInstance.get()

    suspend fun create(data: EnquiryRequest): Boolean {

        val call = api.createEnquiry(token, data.data)
        return call.isSuccessful
    }

}