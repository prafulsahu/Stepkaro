package com.socialsellers.stepkaro.workers

import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.models.WhatsAppGroupResponse
import com.socialsellers.stepkaro.models.whatsapp_group.WhatsAppGroupsResponse

class GroupsWorker {

    private val api = ApiInstance.get()

    suspend fun getGroups(): WhatsAppGroupsResponse? {

        val call = api.groups()

        if (call.isSuccessful) {
            return call.body()
        }

        return null
    }
    suspend fun getGroups2(): WhatsAppGroupResponse? {
        return try {
            val response = api.getWhatsAppGroups()
            if (response.isSuccessful) {
                response.body()
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }


}