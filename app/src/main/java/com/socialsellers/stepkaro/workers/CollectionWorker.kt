package com.socialsellers.stepkaro.workers

import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.models.collection.SingleCollectionResponse
import com.socialsellers.stepkaro.models.collection_static.Datum

class CollectionWorker {

    val api = ApiInstance.get()


    suspend fun getCollection(id: String): SingleCollectionResponse? {
        val call = api.getCollection(id)


        if (call.isSuccessful) {
            if (call.code() == 200) {
                return call.body()
            }
        }
        return null
    }

    suspend fun getCollectionByTag(tag: String): SingleCollectionResponse? {
        val call = api.getCollectionByTag(tag)
        if (call.isSuccessful) {
            if (call.code() == 200) {
                return call.body()
            }
        }
        return null
    }

    suspend fun getAllCollections(): List<Datum>? {
        val call = api.getCollections()
        if (call.isSuccessful) {
            if (call.code() == 200 && call.body()?.data != null) {
                return call.body()?.data
            }
        }
        return null
    }


    suspend fun getOneStaticCollection(id: Int): com.socialsellers.stepkaro.models.collection_static.CollectionResponse? {

        val call = api.getStaticCollection(id)

        if (call.isSuccessful) {
            if (call.code() == 200) {
                return call.body()
            }
        }
        return null
    }

}