package com.socialsellers.stepkaro.utils

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView
class GridSpacingItemDecoration2(
    private val spanCount: Int,
    private val spacing: Int,
    private val includeEdge: Boolean,
    private val isHorizontal: Boolean = false // naya parameter
) : RecyclerView.ItemDecoration() {

    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {
        val position = parent.getChildAdapterPosition(view)
        // Horizontal grid ke liye, index ko row ke hisaab se treat karein
        val index = position % spanCount

        if (isHorizontal) {
            if (includeEdge) {
                outRect.top = spacing - index * spacing / spanCount
                outRect.bottom = (index + 1) * spacing / spanCount
                if (position < spanCount) {
                    outRect.left = spacing
                }
                outRect.right = spacing
            } else {
                outRect.top = index * spacing / spanCount
                outRect.bottom = spacing - (index + 1) * spacing / spanCount
                if (position >= spanCount) {
                    outRect.left = spacing
                }
            }
        } else {
            if (includeEdge) {
                outRect.left = spacing - index * spacing / spanCount
                outRect.right = (index + 1) * spacing / spanCount
                if (position < spanCount) {
                    outRect.top = spacing
                }
                outRect.bottom = spacing
            } else {
                outRect.left = index * spacing / spanCount
                outRect.right = spacing - (index + 1) * spacing / spanCount
                if (position >= spanCount) {
                    outRect.top = spacing
                }
            }
        }
    }
}
