package com.socialsellers.stepkaro.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.view.View
import androidx.annotation.ColorInt
import androidx.annotation.ColorRes
import androidx.annotation.DimenRes
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HorizontalDividerItemDecoration(
    @ColorInt color: Int,
    private val height: Int,
    private val showAtTop: Boolean = false,
    private val showAtBottom: Boolean = false
) : RecyclerView.ItemDecoration() {
    constructor(
        context: Context,
        @ColorRes colorResId: Int,
        @DimenRes heightResId: Int,
        showAtTop: Boolean = false,
        showAtBottom: Boolean = false
    ) : this(
        ContextCompat.getColor(context, colorResId),
        context.resources.getDimensionPixelSize(heightResId),
        showAtTop,
        showAtBottom
    )

    private val dividerPaint: Paint = Paint()

    init {
        dividerPaint.color = color
        dividerPaint.style = Paint.Style.FILL
    }

    override fun onDraw(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
        super.onDraw(c, parent, state)

        val layoutManager = parent.layoutManager as LinearLayoutManager?
        layoutManager?.let {
            val left = parent.paddingLeft
            val right = parent.width - parent.paddingRight

            val childCount = parent.childCount
            for (i in 0 until childCount) {
                val child = parent.getChildAt(i)
                val params = child.layoutParams as RecyclerView.LayoutParams

                var top: Int
                var bottom: Int
                if (showAtTop && i == 0) {
                    top = child.top - params.topMargin - height
                    bottom = top + height
                    c.drawRect(
                        left.toFloat(),
                        top.toFloat(),
                        right.toFloat(),
                        bottom.toFloat(),
                        dividerPaint
                    )
                }

                if (!showAtBottom || i < childCount - 1) {
                    top = child.bottom + params.bottomMargin
                    bottom = top + height
                    c.drawRect(
                        left.toFloat(),
                        top.toFloat(),
                        right.toFloat(),
                        bottom.toFloat(),
                        dividerPaint
                    )
                } else if (showAtBottom && i == childCount - 1) {
                    top = child.bottom + params.bottomMargin
                    bottom = top + height
                    c.drawRect(
                        left.toFloat(),
                        top.toFloat(),
                        right.toFloat(),
                        bottom.toFloat(),
                        dividerPaint
                    )
                }
            }
        }
    }

    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {
        super.getItemOffsets(outRect, view, parent, state)
        if (parent.getChildAdapterPosition(view) == 0 && showAtTop) {
            outRect.top = height
        }
        outRect.bottom = height
    }
}
