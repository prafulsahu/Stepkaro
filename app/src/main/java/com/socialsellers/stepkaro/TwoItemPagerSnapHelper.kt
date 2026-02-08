package com.socialsellers.stepkaro

import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.SnapHelper

class TwoItemPagerSnapHelper : SnapHelper() {

    override fun calculateDistanceToFinalSnap(layoutManager: RecyclerView.LayoutManager, targetView: View): IntArray? {
        if (layoutManager !is LinearLayoutManager) return null
        val out = IntArray(2)
        if (layoutManager.canScrollHorizontally()) {
            out[0] = distanceToStart(targetView, layoutManager)
        }
        out[1] = 0
        return out
    }

    private fun distanceToStart(targetView: View, layoutManager: LinearLayoutManager): Int {
        val params = targetView.layoutParams as RecyclerView.LayoutParams
        return layoutManager.getDecoratedLeft(targetView) - params.leftMargin
    }

    override fun findSnapView(layoutManager: RecyclerView.LayoutManager): View? {
        if (layoutManager is LinearLayoutManager) {
            return findStartView(layoutManager)
        }
        return null
    }

    private fun findStartView(layoutManager: LinearLayoutManager): View? {
        val firstPos = layoutManager.findFirstVisibleItemPosition()
        if (firstPos == RecyclerView.NO_POSITION) {
            return null
        }
        return layoutManager.findViewByPosition(firstPos)
    }

    override fun findTargetSnapPosition(layoutManager: RecyclerView.LayoutManager, velocityX: Int, velocityY: Int): Int {
        if (layoutManager !is LinearLayoutManager) return RecyclerView.NO_POSITION
        val firstPos = layoutManager.findFirstVisibleItemPosition()
        if (firstPos == RecyclerView.NO_POSITION) {
            return RecyclerView.NO_POSITION
        }
        // Advance by two items per "page" scroll.
        return if (velocityX > 0) {
            (firstPos + 2).coerceAtMost(layoutManager.itemCount - 1)
        } else {
            (firstPos - 2).coerceAtLeast(0)
        }
    }
}
