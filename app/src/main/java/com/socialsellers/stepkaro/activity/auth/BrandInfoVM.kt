package com.socialsellers.stepkaro.activity.auth

import androidx.lifecycle.ViewModel
import com.socialsellers.stepkaro.models.user.UserInfo
import com.socialsellers.stepkaro.workers.UserWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class BrandInfoVM:ViewModel() {

    private var _userInfo: MutableStateFlow<UserInfo?> = MutableStateFlow(null)
    val userInfo: StateFlow<UserInfo?> = _userInfo

    suspend fun getUser(token:String){
        _userInfo.value = UserWorker(token = token).getUserInfoWithBrandInfo()
    }

}