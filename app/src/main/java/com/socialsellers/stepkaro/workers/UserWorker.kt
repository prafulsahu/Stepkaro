package com.socialsellers.stepkaro.workers

import android.util.Log
import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.models.FCM
import com.socialsellers.stepkaro.models.auth.AuthResponseDatum
import com.socialsellers.stepkaro.models.plan.PlanId
import com.socialsellers.stepkaro.models.subscription.SubscriptionOrderRes
import com.socialsellers.stepkaro.models.user.UserInfo
import com.socialsellers.stepkaro.models.user.UserInfoX
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class UserWorker(val token: String) {

    val api = ApiInstance.get()

    suspend fun updateUserBrandInfo(uid: Int, logo: Int?, name: String): Boolean {
        val call =
            api.updateBrandInfo(token = token, id = uid, businessLogo = logo, businessName = name)
        return call.isSuccessful
    }


    suspend fun getUserTransactions(): UserInfo? {
        val call = api.getUserTransactions(token)
        if (call.isSuccessful) {
            if (call.code() == 200) {
                return call.body()
            }
        }
        return null
    }

    suspend fun getUserWallet(): UserInfo? {
        val call = api.getUserWallet(token)
        if (call.isSuccessful) {
            if (call.code() == 200) {
                return call.body()
            }
        }
        return null
    }

    suspend fun getUserInfo(): UserInfoX? {
        val call = api.getUserInfo(token)
        if (call.isSuccessful) {
            if (call.code() == 200) {
                return call.body()?.data
            }
        }
        return null
    }

    suspend fun getUserInfoWithBrandInfo(): UserInfo? {
        val call = api.getUserInfoWithBrand(token)
        if (call.isSuccessful) {
            if (call.code() == 200) {
                return call.body()
            }
        }
        return null
    }

    suspend fun getUserNotification(): UserInfo? {
        val call = api.getUserNotification(token)
        if (call.isSuccessful) {
            if (call.code() == 200) {
                return call.body()
            }
        }
        return null
    }

    fun addFcmToken(fcmToken: String) {
        val call = api.addFcmToken(token, FCM(fcmToken))
        call.enqueue(object : Callback<AuthResponseDatum?> {
            override fun onResponse(
                call: Call<AuthResponseDatum?>,
                response: Response<AuthResponseDatum?>
            ) {
            }

            override fun onFailure(call: Call<AuthResponseDatum?>, t: Throwable) {

            }
        })
    }

    suspend fun createSubscriptionOrder(planId: String): SubscriptionOrderRes? {
        val call = api.createSubscriptionOrder(token, PlanId(planId))
        if (call.isSuccessful) {
            if (call.code() == 200) {
                return call.body()?.data
            }
        }
        return null
    }

    suspend fun verifySubscriptionOrder(
        razorpay_payment_id: String,
        razorpay_order_id: String,
        razorpay_signature: String
    ): Boolean {
        val call = api.verifySubscriptionOrder(
            token,
            razorpay_payment_id,
            razorpay_order_id,
            razorpay_signature
        )
        if (call.isSuccessful) {
            if (call.code() == 200) {
                return true
            }
        }
        return false
    }


    suspend fun withdrawUpi(upiId: String): Boolean {

        val call = api.withdrawFromWallet(token = token, upiId = upiId)

        if (call.isSuccessful) {
            if (call.code() == 200) {
                return true
            }
        }

        return false


    }

    suspend fun withdrawBank(
        accountName: String, accountNumber: String, ifscCode: String
    ): Boolean {
        val call = api.withdrawFromWallet(
            token = token,
            accountName = accountName,
            accountNumber = accountNumber,
            ifscCode = ifscCode
        )

        if (call.isSuccessful) {
            if (call.code() == 200) {
                return true
            }
        }

        return false


    }

}