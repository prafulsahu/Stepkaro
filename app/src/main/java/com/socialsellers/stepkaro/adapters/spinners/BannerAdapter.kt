package com.socialsellers.stepkaro.adapters.spinners

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.Selections
import com.socialsellers.stepkaro.activity.ProductInfoActivity
import com.socialsellers.stepkaro.activity.globals.CollectionActivity
import com.socialsellers.stepkaro.databinding.CardBannerItemBinding
import com.socialsellers.stepkaro.models.banner.BannerAttributes
import com.socialsellers.stepkaro.utils.MyUtils.hide
import com.socialsellers.stepkaro.utils.addImageBaseUrl

class BannerAdapter(private val context: Context, private val banners: List<BannerAttributes>?) :
    RecyclerView.Adapter<BannerAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // Assuming your XML layout file is named custom_frame_layout.xml
        val binding =
            CardBannerItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val attributes = banners?.get(position)
        holder.binding.imageView.scaleType = ImageView.ScaleType.FIT_CENTER
        holder.binding.gradient.hide()

        Glide.with(context)
            .load(attributes?.desktop_thumbnail?.url.addImageBaseUrl())
            .placeholder(R.mipmap.ic_launcher_foreground)
            .error(R.drawable.broken_image)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .centerCrop()
            .into(holder.binding.imageView)
//        Picasso.get()
//            .load(attributes?.mobile_thumbnail?.url.addImageBaseUrl())
//            .placeholder(R.mipmap.ic_launcher_foreground)
//            .error(R.drawable.broken_image)
//            .into(holder.binding.imageView, object : Callback {
//                override fun onSuccess() {
////                    holder.binding.gradient.show()
//                    holder.binding.imageView.scaleType = ImageView.ScaleType.CENTER_CROP
//                }
//
//                override fun onError(p0: Exception?) {
//                    holder.binding.gradient.hide()
//                    holder.binding.imageView.scaleType = ImageView.ScaleType.FIT_CENTER
//                }
//            })
        holder.binding.cardBanner.setOnClickListener {
            val linkType = "link"
            val productType = "product"
            val collectionType = "collection"
            when (attributes?.action?.uppercase()) {
                linkType.uppercase() -> {
                    //Intent Browser with Link
                    val i = Intent(Intent.ACTION_VIEW)
                    i.data = Uri.parse(attributes.data);
                    context.startActivity(i);
                }
                collectionType.uppercase() -> {
                    //Show Intent Collection Listing
                    Selections.selectedCollectionID = attributes.data.toIntOrNull()
                    context.startActivity(Intent(context, CollectionActivity::class.java))

                }
                productType.uppercase() -> {
                    //Show Intent Product Info Page
                    val intent = Intent(context, ProductInfoActivity::class.java)
                    intent.putExtra("pid",attributes.data)
                    context.startActivity(intent)
                }
            }
        }
//        holder.binding.bannerDetail.text = buildString {
//            append(attributes.Title)
//            attributes.mobile_banner.data.attributes.caption?.let {
//                appendLine()
//                append(it)
//            }
//        }
    }

    override fun getItemCount(): Int {
        return banners?.size?:0
    }

    inner class ViewHolder(val binding: CardBannerItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    private fun Int.dpToPx(): Int {
        val scale = context.resources.displayMetrics.density
        return (this * scale + 0.5f).toInt()
    }

}
