package com.socialsellers.stepkaro.utils

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.text.Html
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.widget.TextView
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.databinding.DialogAlertBinding
import com.socialsellers.stepkaro.databinding.DialogPermissionBinding

object DialogApp {

    // Alert dialog
    fun alertDialog(mContext: Context, title: String, msg: String) {
        var builder = AlertDialog.Builder(mContext)
        var binding: DialogAlertBinding = DialogAlertBinding.inflate(LayoutInflater.from(mContext))
        builder.setView(binding.root)

        binding.title.text = title
        binding.msg.setText(Html.fromHtml(msg), TextView.BufferType.SPANNABLE)
        //binding.msg.text = msg

        var dialogAlert: AlertDialog = builder.create()
        dialogAlert.apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            window?.setBackgroundDrawableResource(R.color.colorTransparent)
            window?.attributes?.windowAnimations = R.style.DialogAnimation
            setCanceledOnTouchOutside(false)
            window?.setGravity(Gravity.BOTTOM)
        }.show()

        binding.btnOK.setOnClickListener(View.OnClickListener { dialogAlert.dismiss() })
    }

    // Permission mandatory dialog
    fun checkIfPermissionsGranted(mContext: Context) {
        var builder = AlertDialog.Builder(mContext)
        var binding: DialogPermissionBinding =
            DialogPermissionBinding.inflate(LayoutInflater.from(mContext))
        builder.setView(binding.root)

        var dialogAlert: AlertDialog = builder.create()
        dialogAlert.apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            window?.setBackgroundDrawableResource(R.color.colorTransparent)
            window?.attributes?.windowAnimations = R.style.DialogAnimation
            setCanceledOnTouchOutside(false)
            setCancelable(false)
            window?.setGravity(Gravity.BOTTOM)
        }.show()

        binding.btnCancel.setOnClickListener { dialogAlert.dismiss() }
        binding.btnLogout.setOnClickListener {
            val myAppSettings = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + mContext.packageName)
            )
            myAppSettings.addCategory(Intent.CATEGORY_DEFAULT)
            myAppSettings.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            mContext.startActivity(myAppSettings)
            dialogAlert.dismiss()
        }
    }

}