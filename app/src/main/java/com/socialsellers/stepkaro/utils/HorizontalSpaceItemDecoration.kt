package com.socialsellers.stepkaro.utils

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView

class HorizontalSpaceItemDecoration(
    private val padding: Int,
    private val terminalPaddings: Int
) : RecyclerView.ItemDecoration() {

    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {
        val position = parent.getChildAdapterPosition(view)
        val itemCount = state.itemCount
        // Set padding between items
        outRect.left = padding
        // Set terminal padding for the first and last item
        if (position == 0) {
            outRect.left = terminalPaddings
        } else if (position == itemCount - 1) {
            outRect.right = terminalPaddings
        }


    }
}
