package com.socialsellers.stepkaro.adapters.product

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Callback
import com.squareup.picasso.Picasso
import com.socialsellers.stepkaro.activity.ProductInfoActivity
import com.socialsellers.stepkaro.databinding.CardProductImagesBinding
import com.socialsellers.stepkaro.models.product.one.Gallary
import com.socialsellers.stepkaro.utils.addImageBaseUrl
import java.lang.Exception

class ProductGalleryAdapter(
    val mContext: Context,
    val data: List<Gallary>,
    private val selectedImage: ImageView
) :
    RecyclerView.Adapter<ProductGalleryAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: CardProductImagesBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = CardProductImagesBinding
            .inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, @SuppressLint("RecyclerView") position: Int) {
        val view = holder.binding
        val item = data[position]
        Picasso.get().load(item.url.addImageBaseUrl())
            .into(view.image,object: Callback{
                override fun onSuccess() {
                    view.image.setOnClickListener {
                        Picasso.get().load(item.url.addImageBaseUrl()).into(selectedImage)
                        (mContext as ProductInfoActivity).changeIndexValue(position)
                    }
                }

                override fun onError(e: Exception?) {

                }

            })

    }

    override fun getItemCount() = data.size
}