package com.socialsellers.stepkaro.activity.profile

import android.content.Context
import androidx.lifecycle.ViewModel
import com.socialsellers.stepkaro.models.user.UserInfoX
import com.socialsellers.stepkaro.workers.AuthWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ProfileInfoVM:ViewModel() {

    private var _userData: MutableStateFlow<UserInfoX?> = MutableStateFlow(null)
    val userData: StateFlow<UserInfoX?> = _userData

    suspend fun getUser(context: Context, token:String){
        _userData.value = AuthWorker(context).getMe(token)
    }

}