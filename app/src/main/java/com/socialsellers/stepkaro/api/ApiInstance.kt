package com.socialsellers.stepkaro.api

import net.gotev.cookiestore.okhttp.JavaNetCookieJar
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.net.CookieManager
import java.net.CookiePolicy
import java.util.concurrent.TimeUnit

object ApiInstance {
    const val DOMAIN_SITE = "stepkaro.api.socialseller.in"
//    const val DOMAIN_SITE = "ssastore.mtlapi.socialseller.in"

    val DOMAIN = "https://$DOMAIN_SITE"
    val BASE_URL = "${DOMAIN}/api/"

    private val okHttpClient: OkHttpClient by lazy {
        val cookieManager = CookieManager(null, CookiePolicy.ACCEPT_ORIGINAL_SERVER)

        OkHttpClient.Builder().readTimeout(100, TimeUnit.SECONDS)
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }).cookieJar(JavaNetCookieJar(cookieManager)).build()
        
    }

    private val retrofit: Retrofit = lazy {
        Retrofit.Builder().baseUrl(BASE_URL).client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create()).build()
    }.value

    private val apiInterface: ApiInterface by lazy {
        retrofit.create(ApiInterface::class.java)
    }

    fun get(): ApiInterface {
        return apiInterface
    }

    fun getPostal(): ApiInterface {

        val client = OkHttpClient.Builder().readTimeout(20, TimeUnit.SECONDS).build()

        val retrofit = Retrofit.Builder().baseUrl("https://api.postalpincode.in/").client(client)
            .addConverterFactory(GsonConverterFactory.create()).build()

        return retrofit.create(ApiInterface::class.java)
    }

}