package com.socialsellers.stepkaro.dialog

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.WindowManager
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import com.google.android.material.button.MaterialButton
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.frags.SearchVM
import com.socialsellers.stepkaro.utils.MyUtils

class ModalSortBy(
    val context: Context,
    val activity: Activity,
    val viewModel: SearchVM,
    val hitSearch: () -> Unit,
) {

    var finalData:String? = viewModel._sortOption.value

    fun show(){
        val dialog = Dialog(context)
        dialog.setContentView(R.layout.modal_sort_by)
        val lp = WindowManager.LayoutParams()
        lp.copyFrom(dialog.window!!.attributes)
        lp.width = WindowManager.LayoutParams.MATCH_PARENT
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT
        lp.gravity = Gravity.CENTER
        dialog.setCanceledOnTouchOutside(false)
        dialog.window!!.attributes = lp
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.show()

        when(finalData){
            null ->{
                dialog.findViewById<RadioButton>(R.id.defaultSort).isChecked = true
            }
            MyUtils.SortOptions.newest->{
                dialog.findViewById<RadioButton>(R.id.newest).isChecked = true
            }
            MyUtils.SortOptions.oldest->{
                dialog.findViewById<RadioButton>(R.id.oldest).isChecked = true
            }
            MyUtils.SortOptions.priceL2H->{
                dialog.findViewById<RadioButton>(R.id.low2High).isChecked = true
            }
            MyUtils.SortOptions.priceH2L->{
                dialog.findViewById<RadioButton>(R.id.high2Low).isChecked = true
            }
        }

        dialog.findViewById<RadioGroup>(R.id.sortGroup).setOnCheckedChangeListener { radioGroup, i ->

            when (i) {
                R.id.defaultSort -> {
                    finalData = null
                }
                R.id.newest -> {
                    finalData = MyUtils.SortOptions.newest
                }
                R.id.oldest -> {
                    finalData = MyUtils.SortOptions.oldest
                }
                R.id.low2High ->{
                    finalData = MyUtils.SortOptions.priceL2H
                }
                R.id.high2Low ->{
                    finalData = MyUtils.SortOptions.priceH2L
                }
            }

        }

        dialog.findViewById<MaterialButton>(R.id.applyBtn).setOnClickListener {
            if(!viewModel._sortOption.value.equals(finalData,true)) {
                viewModel._sortOption.value = finalData
                hitSearch()
            }
            dialog.dismiss()
        }

        dialog.findViewById<ImageView>(R.id.closeBtn).setOnClickListener { dialog.dismiss() }

    }

}