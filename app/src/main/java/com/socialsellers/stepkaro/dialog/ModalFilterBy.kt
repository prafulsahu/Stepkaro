package com.socialsellers.stepkaro.dialog

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.WindowManager
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.view.isVisible
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipDrawable
import com.google.android.material.chip.ChipGroup
import com.google.android.material.slider.RangeSlider
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.frags.SearchVM
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.workers.CategoryWorker

class ModalFilterBy(
    val context: Context,
    val activity: Activity,
    val viewModel: SearchVM,
    val hitSearch: () -> Unit
) {

    suspend fun show() {
        val dialog = Dialog(context)
        dialog.setContentView(R.layout.modal_filter_by)
        val lp = WindowManager.LayoutParams()
        lp.copyFrom(dialog.window!!.attributes)
        lp.width = WindowManager.LayoutParams.MATCH_PARENT
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT
        lp.gravity = Gravity.CENTER
        dialog.setCanceledOnTouchOutside(false)
        dialog.window!!.attributes = lp
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.show()

        dialog.findViewById<ChipGroup>(R.id.categoryChipGroup).removeAllViews()
        dialog.findViewById<ProgressBar>(R.id.categoryLoading).isVisible = true
        val res = CategoryWorker().getAll(0)
        dialog.findViewById<ProgressBar>(R.id.categoryLoading).isVisible = false
        dialog.findViewById<RangeSlider>(R.id.minPriceRangeSlider).setValues(viewModel._minPrice.value.toFloat())
        dialog.findViewById<TextView>(R.id.minPriceValue).text = "(₹ ${viewModel._minPrice.value})"
        dialog.findViewById<RangeSlider>(R.id.maxPriceRangeSlider).setValues(viewModel._maxPrice.value.toFloat())
        dialog.findViewById<TextView>(R.id.maxPriceValue).text = "(₹ ${viewModel._maxPrice.value})"

        if (res != null && !res.data.isNullOrEmpty()) {
            res.data.forEach {
                val chip = Chip(context)

                val chipDrawable = ChipDrawable.createFromAttributes(
                    context,
                    null,
                    0,
                    R.style.customChip
                )

                chip.setChipDrawable(chipDrawable)
                chip.text = it.name
                chip.id=it.id

                if (!viewModel.selectedCategory.value.isNullOrEmpty()){
                    val listData = viewModel.selectedCategory.value
                    listData.forEach{selectedId ->
                        if(selectedId==it.id)
                            chip.isChecked=true
                    }
                }
                dialog.findViewById<ChipGroup>(R.id.categoryChipGroup).addView(chip)
            }
        }

        dialog.findViewById<RangeSlider>(R.id.minPriceRangeSlider).addOnChangeListener(RangeSlider.OnChangeListener { _, value, _ ->
            dialog.findViewById<TextView>(R.id.minPriceValue).text = "(₹ ${value.toInt()})"
        })

        dialog.findViewById<RangeSlider>(R.id.maxPriceRangeSlider).addOnChangeListener(RangeSlider.OnChangeListener { _, value, _ ->
            dialog.findViewById<TextView>(R.id.maxPriceValue).text = "(₹ ${value.toInt()})"
        })

        dialog.findViewById<ImageView>(R.id.closeBtn).setOnClickListener { dialog.dismiss() }

        dialog.findViewById<MaterialButton>(R.id.applyBtn).setOnClickListener {

            if (dialog.findViewById<RangeSlider>(R.id.minPriceRangeSlider).values[0].toInt() > dialog.findViewById<RangeSlider>(R.id.maxPriceRangeSlider).values[0].toInt()) {
                MyUtils.toastWarning(context, "Minimum Price can not be more than Maximum Price.")
                return@setOnClickListener
            }

            viewModel._minPrice.value = dialog.findViewById<RangeSlider>(R.id.minPriceRangeSlider).values[0].toDouble()
            viewModel._maxPrice.value = dialog.findViewById<RangeSlider>(R.id.maxPriceRangeSlider).values[0].toDouble()
            viewModel._selectedCategory.value = dialog.findViewById<ChipGroup>(R.id.categoryChipGroup).checkedChipIds
            hitSearch()
            MyUtils.toastInfo(context, "Applied Filters")
            dialog.dismiss()
        }
    }
}