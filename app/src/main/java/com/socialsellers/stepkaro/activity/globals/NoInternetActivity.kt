package com.socialsellers.stepkaro.activity.globals

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.socialsellers.stepkaro.databinding.ActivityNoInternetBinding

class NoInternetActivity : AppCompatActivity() {

    lateinit var bind:ActivityNoInternetBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()

        bind = ActivityNoInternetBinding.inflate(layoutInflater)
        setContentView(bind.root)

    }
}