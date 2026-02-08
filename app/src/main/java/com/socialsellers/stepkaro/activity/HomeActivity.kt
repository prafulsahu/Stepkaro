package com.socialsellers.stepkaro.activity

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.navigation.findNavController
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.setupWithNavController
import com.google.firebase.ktx.Firebase
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.ktx.messaging
import com.permissionx.guolindev.PermissionX
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.activity.cart.CartActivity
import com.socialsellers.stepkaro.databinding.ActivityHomeBinding
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.workers.AuthWorker
import com.socialsellers.stepkaro.workers.UserWorker
import kotlinx.coroutines.launch

class HomeActivity : AppCompatActivity() {
    val TAG: String = "HomeActivity Praful"

    lateinit var bind: ActivityHomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()

        bind = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(bind.root)

        val bottomNav = bind.bottomNav
        val navController = findNavController(R.id.navHost)
        bottomNav.setupWithNavController(navController)
//        NavigationUI.setupWithNavController(bottomNav, navController)

        bottomNav.setOnItemSelectedListener { item ->
            if (item.itemId == R.id.cartFragment) {
                startActivity(Intent(this, CartActivity::class.java))
                false // ❗ VERY IMPORTANT
            } else {
                NavigationUI.onNavDestinationSelected(item, navController)
                true
            }
        }


        lifecycleScope.launch {
            try {
                val token = DataStore(this@HomeActivity).getUserToken()
                Log.d(TAG, "onCreate: $token")
                val res = AuthWorker(this@HomeActivity).getUserServer(token)
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        }

        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
            } else {
                val token = DataStore(this).getUserToken()
                val fcmToken = task.result
                UserWorker(token).addFcmToken(fcmToken)
            }
        }

        Firebase.messaging.subscribeToTopic("test_topic")
            .addOnCompleteListener { task ->
                var msg = "Subscribed"
                if (!task.isSuccessful) {
                    msg = "Subscribe failed"
                }
            }

        PermissionX.init(this)
            .permissions(Manifest.permission.POST_NOTIFICATIONS)
            .request { allGranted, _, _ ->
                if (allGranted) {
                    MyUtils.toastInfo(this,"🙂 Thank You ! You will get notification")
                } else {
                    MyUtils.toastWarning(this,"Please allow notification. 😥 You will miss so many updates!! ")
                }
            }

    }

}