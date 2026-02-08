package com.socialsellers.stepkaro.activity.profile

import androidx.lifecycle.ViewModel
import com.socialsellers.stepkaro.models.global.GlobalResponse
import com.socialsellers.stepkaro.models.user.UserInfo
import com.socialsellers.stepkaro.workers.GlobalWorker
import com.socialsellers.stepkaro.workers.UserWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class WithdrawVM:ViewModel() {

    private var _userInfo: MutableStateFlow<UserInfo?> = MutableStateFlow(null)
    val userInfo: StateFlow<UserInfo?> = _userInfo

    private var _globalInfo: MutableStateFlow<GlobalResponse?> = MutableStateFlow(null)
    val globalInfo: StateFlow<GlobalResponse?> = _globalInfo

    suspend fun getWalletInfo(token: String) {
        val data = GlobalWorker(token).getGlobalData()
        if (data != null){
            _globalInfo.value = data
        }

        val result = UserWorker(token).getUserWallet()
        if (result != null) {
            _userInfo.value = result
        }
    }

}