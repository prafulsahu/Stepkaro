package com.socialsellers.stepkaro.activity

import androidx.lifecycle.ViewModel
import com.socialsellers.stepkaro.models.user.notification.NotificationItem
import com.socialsellers.stepkaro.workers.UserWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class NotificationVM : ViewModel() {

    private var _userNotifications: MutableStateFlow<List<NotificationItem>?> = MutableStateFlow(null)
    val userNotifications: StateFlow<List<NotificationItem>?> = _userNotifications


    suspend fun getUserInfo(token:String){
        _userNotifications.value = UserWorker(token).getUserNotification()?.notifications
    }
}