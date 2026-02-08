package com.socialsellers.stepkaro.utils

import android.content.Context
import android.graphics.PointF
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSmoothScroller
import androidx.recyclerview.widget.RecyclerView
import kotlin.math.abs


class ScrollingLinearLayoutManager(
    context: Context?,
    orientation: Int,
    reverseLayout: Boolean,
    private val duration: Int
) :
    LinearLayoutManager(context, orientation, reverseLayout) {
    override fun smoothScrollToPosition(
        recyclerView: RecyclerView, state: RecyclerView.State,
        position: Int
    ) {
        val firstVisibleChild = recyclerView.getChildAt(0)
        val itemHeight = firstVisibleChild.height
        val currentPosition = recyclerView.getChildLayoutPosition(firstVisibleChild)
        var distanceInPixels =
            abs(((currentPosition - position) * itemHeight).toDouble()).toInt()
        if (distanceInPixels == 0) {
            distanceInPixels = abs(firstVisibleChild.y.toDouble()).toInt()
        }
        val smoothScroller: SmoothScroller = SmoothScroller(
            recyclerView.context, distanceInPixels,
            duration
        )
        smoothScroller.targetPosition = position
        startSmoothScroll(smoothScroller)
    }

    private inner class SmoothScroller(context: Context?, distanceInPixels: Int, duration: Int) :
        LinearSmoothScroller(context) {
        private val distanceInPixels: Float
        private val duration: Float

        init {
            this.distanceInPixels = distanceInPixels.toFloat()
            this.duration = duration.toFloat()
        }

        override fun computeScrollVectorForPosition(targetPosition: Int): PointF? {
            return this@ScrollingLinearLayoutManager
                .computeScrollVectorForPosition(targetPosition)
        }

        override fun calculateTimeForScrolling(dx: Int): Int {
            val proportion = dx.toFloat() / distanceInPixels
            return (duration * proportion).toInt()
        }
    }
}
