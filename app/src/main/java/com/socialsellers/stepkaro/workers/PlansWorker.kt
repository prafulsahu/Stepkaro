package com.socialsellers.stepkaro.workers

import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.models.plan.PlansResponse
import com.socialsellers.stepkaro.models.plan_free.PlanFreeResponse

class PlansWorker {

    val api = ApiInstance.get()

    suspend fun getAll(): PlansResponse? {
        val call = api.getPlansList()
        if (call.isSuccessful) {
            return call.body()
        }
        return null
    }

    suspend fun getFree(): PlanFreeResponse? {
        val call = api.getFreePlan()
        if (call.isSuccessful) {
            return call.body()
        }
        return null
    }

}