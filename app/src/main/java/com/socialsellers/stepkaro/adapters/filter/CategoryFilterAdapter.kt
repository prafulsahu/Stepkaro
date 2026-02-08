package com.socialsellers.stepkaro.adapters.filter

import android.content.Context
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.databinding.ItemCategoryBinding
import com.socialsellers.stepkaro.frags.HomeVM
import com.socialsellers.stepkaro.models.category.list.Category

class CategoryFilterAdapter(
    private val context: Context,
    private val viewModel: HomeVM,
    private val categoryList: List<Category>
) : RecyclerView.Adapter<CategoryFilterAdapter.CategoryViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val binding =
            ItemCategoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CategoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val category = categoryList[position]
        holder.bind(category)
    }

    override fun getItemCount(): Int {
        return categoryList.size
    }

    inner class CategoryViewHolder(private val binding: ItemCategoryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.checkBox.setOnCheckedChangeListener { _, isChecked ->
                setChecked(isChecked, categoryList[absoluteAdapterPosition])
            }
            binding.categoryNameTextView.setOnClickListener {
                setChecked(!binding.checkBox.isChecked, categoryList[absoluteAdapterPosition])
            }
        }
        private fun setChecked(isChecked: Boolean, category: Category) {
            if (isChecked) {
                if (!viewModel.contains(category)) viewModel.add(category)
            } else if (viewModel.contains(category)) viewModel.remove(category)
            if (binding.checkBox.isChecked != isChecked) binding.checkBox.isChecked = isChecked
            binding.checkBox.buttonTintList = ColorStateList.valueOf(
                ContextCompat.getColor(
                    context, if (isChecked) R.color.client_color else R.color.divider
                )
            )
        }


        fun bind(category: Category) {
            binding.categoryNameTextView.text = category.name
            binding.checkBox.isChecked = viewModel.contains(category)
        }
    }
}


