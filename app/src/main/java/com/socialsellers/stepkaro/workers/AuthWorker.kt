package com.socialsellers.stepkaro.workers

import android.content.Context
import android.util.Log
import com.socialsellers.stepkaro.Temp
import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.models.PhoneNumberAndOTP
import com.socialsellers.stepkaro.models.auth.LoginRequest
import com.socialsellers.stepkaro.models.auth.RegisterRequest
import com.socialsellers.stepkaro.models.user.UserInfoX
import com.socialsellers.stepkaro.models.user.UserStatsModel
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.MyUtils
import org.json.JSONObject

class AuthWorker(val context: Context) {

    val api = ApiInstance.get()

    suspend fun login(email: String, password: String): Boolean {
        val payload = LoginRequest(email = email, password = password)
        val call = api.login(payload)

        if (call.isSuccessful) {
            if (call.code() == 200) {
                val res = call.body()
                Log.d("asdfsTAG", "login: $res")
                return DataStore(context).setUserData(res!!.data)
            }
        } else {
            if (call.code() == 400) {
                MyUtils.toastError(context, "🔒 Invalid Email or Password")
            }
        }
        return false
    }


    suspend fun signup(
        username: String,
        name: String,
        email: String,
        phone: String,
        password: String,
        state:String,
        city:String
    ): Boolean {

        val payload =
            RegisterRequest(name = name, phone = phone, password = password, state = state, city = city)

        val call = api.register(payload)

        if (call.isSuccessful) {
            if (call.code() == 200) {
                return true
            }
        } else {
            val mainOBJ = JSONObject(call.errorBody()?.string())
            MyUtils.toastError(context, mainOBJ?.getJSONObject("error")?.getString("message") ?: "")
            return false
        }
        return false
    }

    suspend fun getUserServer(token: String): Boolean {
        val call = api.getUserInfo(token)
        val data = call.body()?.data
        if (call.isSuccessful) {
            if (call.code() == 200 && data != null) {
                val res = call.body()
                Temp.userInfoGlobal = data
                //Store In Shared Pref & Return True
                return DataStore(context).setUserData(data)
            }
        } else {
            return false
        }
        return false
    }

    suspend fun getMe(token: String): UserInfoX? {
        Log.d("auth token", "getMe: $token")

        val call = api.getUserInfo(token)

        if (call.isSuccessful) {
            if (call.code() == 200) {
                return call.body()?.data
            }
        }
        return null
    }

    suspend fun getStats(token: String): UserStatsModel? {

        val call = api.getUserStats(token)
        if (call.isSuccessful) {
            if (call.code() == 200) {
                return call.body()
            }
        }
        return null
    }

    suspend fun verifyOTP(phoneNumber: String, verificationId: String): Boolean {

        val call = api.verifyOTP(verificationId, phoneNumber)
        if (call.isSuccessful) {
            if (call.code() == 200) {
                return DataStore(context).setUserData(call.body()!!)
            }

        }
        return false
    }

    suspend fun sendOTPMsg91(phone: String): Boolean {
        val call = api.sendOTPMsg91(PhoneNumberAndOTP(phone))
        if (call.isSuccessful) {
            if (call.code() == 200) {
                return true
            }
        }
        return false
    }

    suspend fun verifyOtpMsg91(phone: String, otp: String): Boolean {

        val call = api.verifyOtpMsg91(PhoneNumberAndOTP(phone, otp))
        if (call.isSuccessful) {
            if (call.code() == 200) {
                return DataStore(context).setUserData(call.body()?.data!!)
            }
        }
        return false
    }
    suspend fun getTermsAndConditions(): String? {
        return try {
            val call = api.getStorePolicy("terms_and_conditions")
            if (call.isSuccessful && call.body() != null) {
                val termsText = call.body()?.data?.termsAndConditions ?: "No data available"
                Log.d("TERMS_API", "Fetched Terms: $termsText")
                termsText
            } else {
                Log.e("TERMS_API", "API Call Failed: ${call.errorBody()?.string()}")
                "Failed to fetch Terms & Conditions"
            }
        } catch (e: Exception) {
            Log.e("TERMS_API", "Exception: ${e.message}")
            "Error fetching Terms & Conditions"
        }
    }


}