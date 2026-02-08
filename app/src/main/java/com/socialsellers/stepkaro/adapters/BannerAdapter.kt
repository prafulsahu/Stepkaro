package com.socialsellers.stepkaro.adapters

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.Selections
import com.socialsellers.stepkaro.activity.ProductInfoActivity
import com.socialsellers.stepkaro.activity.globals.CollectionActivity
import com.socialsellers.stepkaro.databinding.CardOffersBinding
import com.socialsellers.stepkaro.models.banner.BannerData
import com.socialsellers.stepkaro.utils.addImageBaseUrl

class BannerAdapter(private val data: List<BannerData>, private val context: Context) :
    RecyclerView.Adapter<BannerAdapter.OfferHolder>() {

    inner class OfferHolder(val binding: CardOffersBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OfferHolder {
        val bind = CardOffersBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OfferHolder(bind)
    }

    override fun onBindViewHolder(holder: OfferHolder, position: Int) {
        val bind = holder.binding
        val item = data[position]

        //bind.bannerImage
        Glide.with(context).load(item.bannerAttributes.desktop_thumbnail.url.addImageBaseUrl())
            .placeholder(
                R.drawable.circular_loading
            ).error(R.drawable.broken_image)
            .into(bind.bannerImage)

        val linkType = "link"
        val productType = "product"
        val collectionType = "collection"

        bind.bannerCard.setOnClickListener {
            when (item.bannerAttributes.action) {
                linkType -> {
                    //Intent Browser with Link
                    val i = Intent(Intent.ACTION_VIEW)
                    i.data = Uri.parse(item.bannerAttributes.data);
                    context.startActivity(i);
                }

                collectionType -> {
                    //Show Intent Collection Listing
                    Selections.selectedCollectionID = item.bannerAttributes.data.toIntOrNull()
                    context.startActivity(Intent(context, CollectionActivity::class.java))

                }

                productType -> {
                    //Show Intent Product Info Page
                    val intent = Intent(context, ProductInfoActivity::class.java)
                    intent.putExtra("pid", item.bannerAttributes.data)
                    context.startActivity(intent)
                }
            }
        }


    }

    override fun getItemCount() = data.size

}