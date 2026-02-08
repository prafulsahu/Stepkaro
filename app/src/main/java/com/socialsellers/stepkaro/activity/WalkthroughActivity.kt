package com.socialsellers.stepkaro.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.Temp
import com.socialsellers.stepkaro.activity.auth.AuthOTPActivity
import com.socialsellers.stepkaro.activity.auth.SignupActivity
import com.socialsellers.stepkaro.databinding.ActivityWalkthroughBinding
import com.socialsellers.stepkaro.utils.addImageBaseUrl
import com.squareup.picasso.Picasso
import kotlinx.coroutines.launch

class WalkthroughActivity : AppCompatActivity() {

    lateinit var bind: ActivityWalkthroughBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        bind = ActivityWalkthroughBinding.inflate(layoutInflater)
        setContentView(bind.root)
        val url = Temp.brandInfo?.data?.logo_dark?.url
        if (url.isNullOrEmpty()) {
            bind.brandLogo.isVisible = false
            bind.brandName.text = Temp.brandInfo?.data?.name ?: getString(R.string.app_name)
        } else {
            bind.brandName.isVisible = false
            Picasso.get()
                .load(url.addImageBaseUrl())
                .into(bind.brandLogo)
        }
        bind.tagLine.text = Temp.brandInfo?.data?.tagline ?: ""

        lifecycleScope.launch {
            Temp.isLoginCompleted.collect {
                if (it) {
                    finish()
                }
            }
        }


        bind.loginBtn.setOnClickListener {
//            startActivity(Intent(this, LoginActivity::class.java))
            startActivity(Intent(this, AuthOTPActivity::class.java))
        }

        bind.registerBtn.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    SignupActivity::class.java
                )
            )
        }

        bind.registerBtn2.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    SignupActivity::class.java
                )
            )
        }
    }
}