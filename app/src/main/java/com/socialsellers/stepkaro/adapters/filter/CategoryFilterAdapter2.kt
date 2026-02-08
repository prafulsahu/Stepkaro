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

class CategoryFilterAdapter2(
    private val context: Context,
    private val viewModel: HomeVM,
    private val categoryList: List<Category>
) : RecyclerView.Adapter<CategoryFilterAdapter2.CategoryViewHolder>() {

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
            // When checkbox state changes, update the selected category in viewModel
            binding.checkBox.setOnCheckedChangeListener { _, isChecked ->
                setChecked(isChecked, categoryList[absoluteAdapterPosition])
            }

            // Toggle checkbox when category name text is clicked
            binding.categoryNameTextView.setOnClickListener {
                setChecked(!binding.checkBox.isChecked, categoryList[absoluteAdapterPosition])
            }
        }

        private fun setChecked(isChecked: Boolean, category: Category) {
            // Update selected category in viewModel when checkbox state changes
            if (isChecked) {
                viewModel.addSelectedCategory(category.id)  // Use add method to support multiple selections
            } else {
                viewModel.removeSelectedCategory(category.id)  // Use remove method for deselecting
            }

            // Update checkbox state and tint
            binding.checkBox.isChecked = isChecked
            binding.checkBox.buttonTintList = ColorStateList.valueOf(
                ContextCompat.getColor(context, if (isChecked) R.color.client_color else R.color.divider)
            )
        }

        fun bind(category: Category) {
            // Bind category name and checkbox state
            binding.categoryNameTextView.text = category.name
            binding.checkBox.isChecked = viewModel.containsCategory(category.id)  // Check if category is selected
        }
    }
}
