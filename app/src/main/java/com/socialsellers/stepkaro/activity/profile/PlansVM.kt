package com.socialsellers.stepkaro.activity.profile

import androidx.lifecycle.ViewModel
import com.socialsellers.stepkaro.models.plan.PlansResponse
import com.socialsellers.stepkaro.models.plan_free.PlanFreeResponse
import com.socialsellers.stepkaro.models.user.UserInfoX
import com.socialsellers.stepkaro.workers.PlansWorker
import com.socialsellers.stepkaro.workers.UserWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class PlansVM : ViewModel() {

    private var _userInfo: MutableStateFlow<UserInfoX?> = MutableStateFlow(null)
    val userInfo: StateFlow<UserInfoX?> = _userInfo

    private var _planList: MutableStateFlow<PlansResponse?> = MutableStateFlow(null)
    val planList: StateFlow<PlansResponse?> = _planList

    private var _planFree: MutableStateFlow<PlanFreeResponse?> = MutableStateFlow(null)
    val planFree: StateFlow<PlanFreeResponse?> = _planFree

    suspend fun getPlans(){
        _planList.value = PlansWorker().getAll()
    }

    suspend fun getFreePlan(){
        _planFree.value = PlansWorker().getFree()
    }

    suspend fun getUserInfo(token:String){
        _userInfo.value = UserWorker(token).getUserInfo()
    }

    fun refreshPage(){
        _userInfo.value = null
        _planList.value = null
        _planFree.value = null
    }
}