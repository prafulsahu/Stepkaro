package com.socialsellers.stepkaro.workers

import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.utils.api_call_helper.ApiCallHelper

class WalletWorker {
    val api = ApiInstance.get()
    val helper = ApiCallHelper()

    suspend fun getTransactions(token: String) = helper.apiCall { api.getTransactions(token) }

    suspend fun getSingleTransaction(token: String, id: String) = helper.apiCall {
        api.getSingleTransaction(token, id)
    }

    suspend fun withDraw(token: String, id: String) = helper.apiCall {
        api.withDraw(token, id)
    }

}