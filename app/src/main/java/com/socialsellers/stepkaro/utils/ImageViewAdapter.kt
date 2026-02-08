package com.socialsellers.stepkaro.utils

import android.content.Context
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.utils.MyUtils.outlineProvider

class ImageViewAdapter(private val context: Context, private val imageUrls: List<String>) :
    RecyclerView.Adapter<ImageViewAdapter.ViewHolder>() {
    companion object {
        fun <T> List<T>.getImages(selector: (T) -> String): List<String> {
            return this.map(selector)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val context = parent.context
        val imageView = ImageView(context)

        // Calculate item width
        val itemWidth = (parent.resources.displayMetrics.widthPixels * 0.80).toInt()

        // Set layout params
        imageView.layoutParams =
            ViewGroup.LayoutParams(itemWidth, ViewGroup.LayoutParams.MATCH_PARENT)
        imageView.scaleType = ImageView.ScaleType.FIT_XY

        // Set corner radius and clip the image
        val cornerRadius = context.resources.getDimension(R.dimen.banner_corner_radius)
        imageView.outlineProvider = outlineProvider(cornerRadius)
        imageView.clipToOutline = true

        return ViewHolder(imageView)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val imageUrl =
            imageUrls[position/* % imageUrls.size*/] // Calculate position modulo imageUrls.size
        holder.bind(imageUrl)
    }

    override fun getItemCount(): Int {
        return imageUrls.size //Int.MAX_VALUE
    }

    inner class ViewHolder(private val imageView: ImageView) : RecyclerView.ViewHolder(imageView) {

        fun bind(imageUrl: String) {
            Picasso.get()
                .load(imageUrl)
                .placeholder(com.denzcoskun.imageslider.R.drawable.default_loading)
                .into(imageView)
        }
    }

    private fun Int.dpToPx(): Int {
        val scale = context.resources.displayMetrics.density
        return (this * scale + 0.5f).toInt()
    }

}
