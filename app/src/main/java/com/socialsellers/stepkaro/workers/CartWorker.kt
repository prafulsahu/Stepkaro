package com.socialsellers.stepkaro.workers

import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.models.cart.cart_request.CartRequest
import com.socialsellers.stepkaro.models.cart.cart_response.CartData

class CartWorker {

    suspend fun getCart(token: String): CartData? {
        val api = ApiInstance.get()

        val call = api.getConsumerCart(token)

        if (call.isSuccessful) {
            if (call.code() == 200) {
                if (call.body() != null) {
                    return call.body()!!.data
                }
            }
        }

        return null
    }

    suspend fun addToCart(token: String, data: CartRequest): Any? {
        val api = ApiInstance.get()

        val call = api.addToCart(token, data)

        if (call.isSuccessful) {
            if (call.code() == 200) {
                if (call.body() != null) {
                    return call.body()!!
                }
            }
        }

        return null
    }

    suspend fun removeFromCart(token: String, id: String): Any? {
        val api = ApiInstance.get()

        val call = api.removeFromCart(token, id)

        if (call.isSuccessful) {
            if (call.code() == 200) {
                if (call.body() != null) {
                    return call.body()!!
                }
            }
        }

        return null
    }


}