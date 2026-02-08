package com.socialsellers.stepkaro.activity.globals

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.socialsellers.stepkaro.R

class BanActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        setContentView(R.layout.activity_ban)
    }
}