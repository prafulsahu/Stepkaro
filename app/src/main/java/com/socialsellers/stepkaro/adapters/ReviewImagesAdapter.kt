package com.socialsellers.stepkaro.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialsellers.stepkaro.databinding.ReviewCardImageBinding
import com.socialsellers.stepkaro.utils.MyUtils.hide
import com.socialsellers.stepkaro.utils.MyUtils.show

class ReviewImagesAdapter(
    val context: Context, val data: MutableList<String>, val openImagePicker: () -> Unit = {}
) : RecyclerView.Adapter<ReviewImagesAdapter.ReviewImagesViewHolder>() {

    class ReviewImagesViewHolder(val view: ReviewCardImageBinding) :
        RecyclerView.ViewHolder(view.root) {}

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewImagesViewHolder {
        val bind =
            ReviewCardImageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ReviewImagesViewHolder(bind)
    }

    override fun onBindViewHolder(holder: ReviewImagesViewHolder, position: Int) {
        val image = data[position]
        val bind = holder.view
        if (image == "") {
            bind.addImgCard.show()
            bind.img.hide()
        } else {
            bind.addImgCard.hide()
            bind.img.show()
            Glide.with(context).load(image).into(bind.img)
        }
        bind.addImgCard.setOnClickListener {
            openImagePicker()
        }
    }

    override fun getItemCount(): Int {
        return data.size
    }

    fun addData(item: String) {
        data.add(item)
        notifyItemInserted(data.indexOf(item))
        notifyItemChanged(data.indexOf(item))
    }
}