package com.socialsellers.stepkaro.workers

import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.models.banner.BannerAttributes
import com.socialsellers.stepkaro.models.marquee.MarqueeData

class BannerWorker {

    private val api = ApiInstance.get()


    suspend fun getBanner(): List<BannerAttributes> {

        val call = api.getBanners()

        if (call.isSuccessful) {
            if (call.code() == 200) {
                if (call.body() != null) {
                    return call.body()!!.data
                }
            }
        }

        return emptyList()
    }

    suspend fun getMarquee(): List<MarqueeData> {

        val call = api.getMarquee()

        if (call.isSuccessful) {
            if (call.code() == 200) {
                if (call.body() != null) {
                    return call.body()!!.data
                }
            }
        }

        return emptyList()
    }

    suspend fun getSeparatorBanners(): List<BannerAttributes> {
        val call = api.getBanners()

        if (call.isSuccessful && call.code() == 200) {
            call.body()?.let { response ->
                return response.data.filter { it.type == "SEPARATOR" }
            }
        }

        return emptyList()
    }



}