package com.socialsellers.stepkaro.services

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.google.gson.Gson
import com.socialsellers.stepkaro.models.FCMNotificationDTO
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.NotificationHelper
import com.socialsellers.stepkaro.workers.UserWorker

const val TAG = "FCM_RESELLER"

class FirebaseMsgService : FirebaseMessagingService(){
    override fun onNewToken(token: String) {
        val jwt = DataStore(baseContext).getUserToken()
        UserWorker(jwt).addFcmToken(fcmToken = token)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {

        if (remoteMessage.data.isEmpty()) return


//        val jsonString = Gson().toJson(remoteMessage.data)
//        val notifObj = Gson().fromJson(jsonString, FCMNotificationDTO::class.java)
//        Log.d(TAG,"Message: ${remoteMessage.data}")

        val notifObj = FCMNotificationDTO(
            title = remoteMessage.data["title"] ?: "",
            body = remoteMessage.data["body"] ?: "",
            image = remoteMessage.data["image"] ?: "",
            message = ""
        )

        NotificationHelper(applicationContext).createNotification(data=notifObj)

    }
}