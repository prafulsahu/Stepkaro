package com.socialsellers.stepkaro.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.socialsellers.stepkaro.databinding.ActivityOrderInfoBinding

class OrderInfoActivity : AppCompatActivity() {

    lateinit var bind: ActivityOrderInfoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        bind = ActivityOrderInfoBinding.inflate(layoutInflater)
        setContentView(bind.root)

        val oid = intent.getStringExtra("oid")

        if (oid == null) {
            finish()
            return
        }


    }
}