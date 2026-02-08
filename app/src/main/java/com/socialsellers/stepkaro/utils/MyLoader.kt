package com.socialsellers.stepkaro.utils

import android.app.AlertDialog
import android.content.Context
import android.view.Gravity
import android.view.LayoutInflater
import android.view.Window
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.databinding.LayoutCustomLoadingBinding

class MyLoader {

    private lateinit var dialogAlert: AlertDialog
    private lateinit var binding: LayoutCustomLoadingBinding

    // Initialize loader
    fun init(mContext: Context) {
        val builder = AlertDialog.Builder(mContext)
        binding = LayoutCustomLoadingBinding.inflate(LayoutInflater.from(mContext))
        builder.setView(binding.root)

        dialogAlert = builder.create()
        dialogAlert.apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            window?.setBackgroundDrawableResource(R.color.colorTransparent)
            window?.setLayout(-1, -2)
            setCanceledOnTouchOutside(false)
            setCancelable(false)
            window?.setGravity(Gravity.CENTER)
        }
    }

    // Show loader
    fun show(message: String?) {
        if (!dialogAlert.isShowing) {
            binding.txtMessage.text = message
            dialogAlert.show()
        }
    }

    // Stop loader
    fun dismiss() {
        if (dialogAlert.isShowing)
            dialogAlert.dismiss()
    }
}