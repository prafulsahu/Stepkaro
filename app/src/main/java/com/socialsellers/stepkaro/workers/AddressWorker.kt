package com.socialsellers.stepkaro.workers


import android.util.Log
import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.models.address.get.AddressGetResponse
import com.socialsellers.stepkaro.models.address.post.AddressAddReq
import com.socialsellers.stepkaro.models.address.post.AddressAddResponse
import com.socialsellers.stepkaro.models.address.put.AddressDTO

class AddressWorker(val token: String) {

    val api = ApiInstance.get()

    suspend fun getAddressList(id: Int): AddressGetResponse? {
        val call = api.getAddressList(token)
        if (call.isSuccessful) {
            return call.body()
        }
        return null
    }

    suspend fun addAddress(addressAddReq: AddressAddReq): AddressAddResponse? {
        val call = api.addAddresses(token, addressAddReq)
        Log.d("Add adress", "addAddress: $call")
        Log.d("Add adress", "addAddress: ${call.body()}")
        if (call.isSuccessful) {
            return call.body()
        }
        return null
    }

    suspend fun delete(id: Int): Boolean {
        val call = api.deleteAddress(token, id)
        if (call.isSuccessful) {
            return true
        }
        return false
    }

    suspend fun update(id: Int, data: AddressDTO): Boolean {
        val call = api.updateAddress(token, id, data)
        if (call.isSuccessful) {
            return true
        }
        return false
    }

}