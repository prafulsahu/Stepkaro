package com.socialsellers.stepkaro.utils

import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatImageView

class AspectRatioImageView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : AppCompatImageView(context, attrs, defStyleAttr) {

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)

        drawable?.let {
            val width = MeasureSpec.getSize(widthMeasureSpec)
            val height = (width * it.intrinsicHeight.toFloat() / it.intrinsicWidth).toInt()
            setMeasuredDimension(width, height)
        }
    }
}