package com.socialsellers.stepkaro.utils

import android.content.Context
import android.os.Bundle
import android.view.Window
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.socialsellers.stepkaro.R

class ZoomActivity : AppCompatActivity() {

    private var appContext: Context? = null
    private var img: com.socialsellers.stepkaro.utils.TouchImageView? = null

    override fun onResume() {
        super.onResume()
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)
    }

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        setContentView(R.layout.activity_zoom)
        init()
    }

    private fun init() {
        appContext = this
        val url = intent.extras!!.getString("data")
        img = com.socialsellers.stepkaro.utils.TouchImageView(appContext)

        if (url!!.isNotEmpty()) {
            Glide.with(this).load(url).placeholder(R.drawable.circular_loading).error(R.drawable.broken_image).into(img!!)
            img!!.setMaxZoom(15f)
            setContentView(img)
        } else finish()
    }

}