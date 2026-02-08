package com.socialsellers.stepkaro.modal_sheets

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.socialsellers.stepkaro.R

class ReviewBottomModalSheet : BottomSheetDialogFragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.review_btm_sheet, container, false)
    }
    companion object{
        val TAG = "ReviewBottomModalSheet"
    }
}