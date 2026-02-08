package com.socialsellers.stepkaro.dialog

import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.WindowManager
import com.google.android.material.button.MaterialButton
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.activity.cart.CartActivity

class CartAddedPopUp(val activity: Activity) {

    fun show() {

        val dialog = Dialog(activity)
        dialog.setContentView(R.layout.pop_up_success_cart)
        val lp = WindowManager.LayoutParams()

        lp.copyFrom(dialog.window!!.attributes)

        lp.width = WindowManager.LayoutParams.MATCH_PARENT
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT
        lp.gravity = Gravity.CENTER

        dialog.window!!.attributes = lp
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog.show()

        val cartBtn = dialog.findViewById<MaterialButton>(R.id.cartBtn)
        val shopBtn = dialog.findViewById<MaterialButton>(R.id.shoppingBtn)

        shopBtn.setOnClickListener {
            dialog.dismiss()
            activity.finish()
        }

        cartBtn.setOnClickListener {
            dialog.dismiss()
            activity.finish()
            val intent = Intent(activity,CartActivity::class.java)
            activity.startActivity(intent)
        }

    }

}