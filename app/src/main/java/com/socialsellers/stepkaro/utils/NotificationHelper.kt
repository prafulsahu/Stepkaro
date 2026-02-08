package com.socialsellers.stepkaro.utils

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.squareup.picasso.Picasso
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.models.FCMNotificationDTO
import java.util.Date


const val TAG = "NotificationHelper"

class NotificationHelper(val context: Context) {

    private val groupKey = "ResellerApp"

    @SuppressLint("MissingPermission")
    fun createNotification(data: FCMNotificationDTO) {


        val notifID = Date().time.toInt()
        val channelID = "TEST${Date().time}"
        val channelName = "TESTY-${Date().time}"

        Log.d(TAG, "Channel: ID($channelID) NAME($channelName)")

        val notificationManagerCompat = NotificationManagerCompat.from(context)

        val channel =
            NotificationChannel(channelID, channelName, NotificationManager.IMPORTANCE_DEFAULT)
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)

        val callbackImage = object : com.squareup.picasso.Target {
    
            override fun onBitmapLoaded(bitmap: Bitmap?, from: Picasso.LoadedFrom?) {

                val builder = NotificationCompat.Builder(context, channelID)
                    .setSmallIcon(R.drawable.brand_logo)
                    .setContentTitle(data.title)
                    .setContentText(data.body)
                    .setAutoCancel(true)
//            .setContentIntent(pendingIntent)
                    .setLargeIcon(bitmap)
                    .setGroup(groupKey)
                    .setCategory(NotificationCompat.CATEGORY_MESSAGE)
                    .setStyle(NotificationCompat.BigPictureStyle().bigPicture(bitmap))
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT).build()



                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !NotificationManagerCompat.from(
                        context
                    ).areNotificationsEnabled()
                ) {
                    // Request notification permission from the user
                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)

                } else {
                    notificationManagerCompat.notify(notifID, builder)
                }


            }

            override fun onBitmapFailed(e: Exception?, errorDrawable: Drawable?) {


            }

            override fun onPrepareLoad(placeHolderDrawable: Drawable?) {

            }


        }


        if (data.image.isNotEmpty()) {
            val uiHandler = Handler(Looper.getMainLooper())
            uiHandler.post {
                Picasso.get().load(data.image)
                    .into(callbackImage)
            }


        } else {
            val builder = NotificationCompat.Builder(context, channelID)
                .setSmallIcon(R.drawable.ic_shop)
                .setContentTitle(data.title)
                .setContentText(data.body)
                .setAutoCancel(true)
//            .setContentIntent(pendingIntent)
                .setGroup(groupKey)
                .setCategory(NotificationCompat.CATEGORY_MESSAGE)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT).build()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !NotificationManagerCompat.from(
                    context
                ).areNotificationsEnabled()
            ) {
                // Request notification permission from the user
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)

            } else {
                notificationManagerCompat.notify(notifID, builder)
            }

        }


    }

}