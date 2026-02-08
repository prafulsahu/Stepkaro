package com.socialsellers.stepkaro.workers

import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.models.user.bankdetails.BankDetails
import com.socialsellers.stepkaro.models.user.bankdetails.BankDetailsAddUpdateResponse

class BankDetailsWorker(val token: String) {

    val api = ApiInstance.get()

    suspend fun getBankDetailsList(): List<BankDetails>? {
        val call = api.getBankDetailsList(token)
        if (call.isSuccessful) {
            return call.body()?.data
        }
        return null
    }

    suspend fun addBankDetails(bandkDetailsAddReq: BankDetails): BankDetailsAddUpdateResponse? {
        val call = api.addBankDetails(token, bandkDetailsAddReq)
        if (call.isSuccessful) {
            return call.body()
        }
        return null
    }

    suspend fun updateBankDetails(
        bandkDetails: BankDetails,
        id: String
    ): BankDetailsAddUpdateResponse? {
        val call = api.updateBankDetails(token, id, (bandkDetails))
        if (call.isSuccessful) {
            return call.body()
        }
        return null
    }

    suspend fun delete(id: String): Boolean {
        val call = api.deleteBankDetails(token, id)
        if (call.isSuccessful) {
            return true
        }
        return false
    }

}