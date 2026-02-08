package com.socialsellers.stepkaro.utils

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.view.View
import androidx.recyclerview.widget.RecyclerView

class SlideDownFadeAnimator : RecyclerView.ItemAnimator() {

    override fun animateDisappearance(
        holder: RecyclerView.ViewHolder,
        preLayoutInfo: ItemHolderInfo,
        postLayoutInfo: ItemHolderInfo?
    ): Boolean {
        val animatorSet = createAnimator(holder.itemView, 0f, -holder.itemView.height.toFloat())
        animatorSet.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                dispatchAnimationFinished(holder)
            }
        })
        animatorSet.start()
        return true
    }

    override fun animateAppearance(
        holder: RecyclerView.ViewHolder,
        preLayoutInfo: ItemHolderInfo?,
        postLayoutInfo: ItemHolderInfo
    ): Boolean {
        holder.itemView.alpha = 0f
        holder.itemView.translationY = -holder.itemView.height.toFloat()
        val animatorSet = createAnimator(holder.itemView, 1f, 0f)
        animatorSet.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                dispatchAnimationFinished(holder)
            }
        })
        animatorSet.start()
        return true
    }

    override fun animatePersistence(
        viewHolder: RecyclerView.ViewHolder,
        preLayoutInfo: ItemHolderInfo,
        postLayoutInfo: ItemHolderInfo
    ): Boolean {
        return false
    }

    override fun animateChange(
        oldHolder: RecyclerView.ViewHolder,
        newHolder: RecyclerView.ViewHolder,
        preLayoutInfo: ItemHolderInfo,
        postLayoutInfo: ItemHolderInfo
    ): Boolean {
        return false
    }

    override fun runPendingAnimations() {
        // No-op
    }

    override fun endAnimation(item: RecyclerView.ViewHolder) {
        item.itemView.clearAnimation()
    }

    override fun endAnimations() {
        // No-op
    }

    override fun isRunning(): Boolean {
        return false
    }

    private fun createAnimator(
        view: View,
        endAlpha: Float,
        endTranslationY: Float
    ): ObjectAnimator {
        val animator = ObjectAnimator.ofFloat(view, View.ALPHA, view.alpha, endAlpha)
        animator.duration = 300
        animator.addUpdateListener {
            val progress = it.animatedFraction
            view.translationY = -view.height * (1 - progress)
        }
        return animator
    }
}
