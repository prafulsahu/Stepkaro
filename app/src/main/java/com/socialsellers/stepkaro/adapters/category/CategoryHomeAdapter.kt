package com.socialsellers.stepkaro.adapters.category

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.activity.SubCategoryActivity
import com.socialsellers.stepkaro.databinding.CardCategoryBinding
import com.socialsellers.stepkaro.models.category.list.CategoryList
import com.socialsellers.stepkaro.utils.addImageBaseUrl

class CategoryHomeAdapter(private val data: CategoryList?, private val context: Context) :
    RecyclerView.Adapter<CategoryHomeAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: CardCategoryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            CardCategoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bind = holder.binding
        val item = data?.data?.get(position)

        // Handle first and last item margins
        if (position == 0) {
            val layoutParams = ViewGroup.MarginLayoutParams(bind.root.layoutParams)
            layoutParams.setMargins(20, 0, 0, 0)
            bind.root.layoutParams = layoutParams
        }
        if (position == (data?.data?.size ?: 0) - 1) {
            val layoutParams = ViewGroup.MarginLayoutParams(bind.root.layoutParams)
            layoutParams.setMargins(0, 0, 20, 0)
            bind.root.layoutParams = layoutParams
        }

        bind.name.text = item?.name
        Glide.with(context)
            .load(item?.thumbnail?.url.addImageBaseUrl())
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .placeholder(R.drawable.svg_loading_text)  // Added placeholder image
            .error(R.drawable.img_sample_category_cover)  // Added error image
            .centerCrop()
            .into(bind.thumb)

        // OnClick: Open SubCategoryActivity instead of CategoryActivity
        bind.cardCategory.setOnClickListener {
            val intent = Intent(context, SubCategoryActivity::class.java)
            intent.putExtra("category_id", item?.id)  // Pass category ID
            context.startActivity(intent)
        }
    }

    override fun getItemCount() = data?.data?.size ?: 0
}
