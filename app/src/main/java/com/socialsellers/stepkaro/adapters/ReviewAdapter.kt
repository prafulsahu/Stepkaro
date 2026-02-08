package com.socialsellers.stepkaro.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.databinding.ProductReviewCardBinding
import com.socialsellers.stepkaro.databinding.ReviewCardImageBinding
import com.socialsellers.stepkaro.models.product.one.review.Gallery
import com.socialsellers.stepkaro.models.product.one.review.ReviewData

class ReviewAdapter(
    val data: List<ReviewData>,
    val context: Context,
    val foo: (ProductReviewCardBinding, Int) -> Unit = { a, b ->

    }
) : RecyclerView.Adapter<ReviewAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ProductReviewCardBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            ProductReviewCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.rating.rating = data[position].rating.toFloat()
        holder.binding.ratingText.text = data[position].rating.toString()
        holder.binding.reviewContent.text = data[position].review
        holder.binding.userName.text = data[position].user?.name ?: data[position].name
        holder.binding.reviewDate.text = "Review on ${data[position].createdAt.split("T")[0]}"
        val userAvatar = data[position].user?.avatar
        if (userAvatar != null) {
            Glide.with(context).load(userAvatar.url).placeholder(R.drawable.svg_loading_text)
                .error(R.drawable.broken_image).into(holder.binding.userAvatar)
        }
        if (data[position].gallery.isNotEmpty()) holder.binding.reviewImagesRv.adapter =
            ReviewImageAdapter(data[position].gallery, context)

        foo.invoke(holder.binding, position)
    }

    override fun getItemCount() = data.size ?: 0
}


class ReviewImageAdapter(val data: List<Gallery>, val context: Context) :
    RecyclerView.Adapter<ReviewImageAdapter.ReviewImageViewHolder>() {

    inner class ReviewImageViewHolder(val binding: ReviewCardImageBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewImageViewHolder {
        val binding =
            ReviewCardImageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ReviewImageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReviewImageViewHolder, position: Int) {
        val imageUrl = data[position].url

        Glide.with(context)
            .load(imageUrl)
            .placeholder(R.drawable.svg_loading_text)
            .error(R.drawable.broken_image)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .into(holder.binding.img)

        // Handle image click event
        holder.binding.img.setOnClickListener {
            showZoomableImageDialog(imageUrl)
        }
    }

    override fun getItemCount() = data.size ?: 0

    private fun showZoomableImageDialog(imageUrl: String) {
        val dialog = android.app.Dialog(context)
        dialog.setContentView(R.layout.dialog_zoom_image)

        val photoView = dialog.findViewById<com.github.chrisbanes.photoview.PhotoView>(R.id.photoView)
        Glide.with(context)
            .load(imageUrl)
            .placeholder(R.drawable.svg_loading_text)
            .error(R.drawable.broken_image)
            .into(photoView)

        dialog.show()
    }
}