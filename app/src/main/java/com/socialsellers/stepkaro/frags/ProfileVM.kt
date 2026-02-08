package com.socialsellers.stepkaro.frags

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialsellers.stepkaro.models.user.UserInfoX
import com.socialsellers.stepkaro.models.user.UserStatsModel
import com.socialsellers.stepkaro.workers.AuthWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileVM:ViewModel() {

    private var _userData: MutableStateFlow<UserInfoX?> = MutableStateFlow(null)
    val userData: StateFlow<UserInfoX?> = _userData

     suspend fun getUser(context:Context,token:String){
        _userData.value = AuthWorker(context).getMe(token)
    }

    private var _statsData: MutableStateFlow<UserStatsModel?> = MutableStateFlow(null)
    val statsData: StateFlow<UserStatsModel?> = _statsData

    suspend fun getStats(context:Context,token:String) {
        _statsData.value= AuthWorker(context).getStats(token)
    }

    private val _termsData = MutableStateFlow<String?>(null)
    val termsData: StateFlow<String?> = _termsData

    fun fetchTermsAndConditions(context: Context) {
        viewModelScope.launch {
            _termsData.value = null
            _termsData.value = AuthWorker(context).getTermsAndConditions()
        }
    }
}