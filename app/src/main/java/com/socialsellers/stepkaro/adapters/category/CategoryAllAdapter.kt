package com.socialsellers.stepkaro.adapters.category

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.Selections
import com.socialsellers.stepkaro.activity.SubCategoryActivity
import com.socialsellers.stepkaro.databinding.CardCategoryAllBinding
import com.socialsellers.stepkaro.models.category.list.Category
import com.socialsellers.stepkaro.utils.addImageBaseUrl

class CategoryAllAdapter(private val data: List<Category>, private val context: Context) :
    RecyclerView.Adapter<CategoryAllAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: CardCategoryAllBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            CardCategoryAllBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount() = data.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val view = holder.binding
        val item = data[position]

        view.name.text = item?.name

        if (item.thumbnail != null && !item.thumbnail.url.isNullOrEmpty()) {
            Glide.with(context).load(item.thumbnail.url.addImageBaseUrl()).placeholder(com.denzcoskun.imageslider.R.drawable.default_loading).error(R.drawable.broken_image).diskCacheStrategy(
                DiskCacheStrategy.ALL
            ).into(view.thumb)
        }

        view.cardCategory.setOnClickListener {
            Selections.selectedCategoryID = item.id
            val i = Intent(context, SubCategoryActivity::class.java).apply {
                putExtra("category_id", item.id)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(i)
        }


    }

}