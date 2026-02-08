package com.socialsellers.stepkaro.adapters.category

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.activity.ProductActivity
import com.socialsellers.stepkaro.databinding.CardSubcategoryBinding
import com.socialsellers.stepkaro.models.SubCategory
import com.socialsellers.stepkaro.utils.addImageBaseUrl

class SubCategoryAdapter(
    private val data: List<SubCategory>,
    private val context: Context
) : RecyclerView.Adapter<SubCategoryAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: CardSubcategoryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            CardSubcategoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bind = holder.binding
        val item = data[position]

        bind.name.text = item.name
        Glide.with(context)
            .load(item.thumbnail?.url.addImageBaseUrl())
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .placeholder(R.drawable.svg_loading_text)
            .error(R.drawable.img_sample_product)
            .centerCrop()
            .into(bind.thumb)

        // Open ProductActivity when clicking a subcategory
        bind.cardCategory.setOnClickListener {
            val intent = Intent(context, ProductActivity::class.java)
            intent.putExtra("sub_category_id", item.id)
            context.startActivity(intent)
        }
    }

    override fun getItemCount() = data.size
}
