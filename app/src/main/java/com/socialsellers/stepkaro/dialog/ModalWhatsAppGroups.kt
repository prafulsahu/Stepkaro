package com.socialsellers.stepkaro.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.WindowManager
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.adapters.WhatsAppGroupAdapter
import com.socialsellers.stepkaro.models.whatsapp_group.WhatsAppGroupItem

class ModalWhatsAppGroups(val context: Context, val groups: List<WhatsAppGroupItem>)  {


    fun show() {
        val dialog = Dialog(context)
        dialog.setContentView(R.layout.modal_whatsapp_groups)
        val lp = WindowManager.LayoutParams()

        lp.copyFrom(dialog.window!!.attributes)

        lp.width = WindowManager.LayoutParams.MATCH_PARENT
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT
        lp.gravity = Gravity.CENTER

        dialog.window!!.attributes = lp
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog.show()

        val close = dialog.findViewById<ImageView>(R.id.close)
        val groupRv = dialog.findViewById<RecyclerView>(R.id.groupRv)

        groupRv.adapter = WhatsAppGroupAdapter(groups,context)

        close.setOnClickListener {
            dialog.dismiss()
        }

    }

}