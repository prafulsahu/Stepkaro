package com.socialsellers.stepkaro.adapters.product

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.lifecycle.LifecycleCoroutineScope
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.activity.ProductInfoActivity
import com.socialsellers.stepkaro.activity.globals.AddToCartActivity
import com.socialsellers.stepkaro.databinding.CardProductBinding
import com.socialsellers.stepkaro.models.product.all.ProductListItem
import com.socialsellers.stepkaro.utils.MyUtils.adds
import com.socialsellers.stepkaro.utils.addImageBaseUrl
import com.socialsellers.stepkaro.utils.isNetworkAvailable
import com.socialsellers.stepkaro.utils.showSnackbar
import com.socialsellers.stepkaro.utils.toastError
import com.socialsellers.stepkaro.workers.ProductWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProductAdapter2(
    private var data: List<ProductListItem>?,
    private val context: Context,
    private val lifecycleScope: LifecycleCoroutineScope
) : RecyclerView.Adapter<ProductAdapter2.ViewHolder>() {

    private val _isSelectionMode = MutableStateFlow(false)
    val isSelectionMode: StateFlow<Boolean> = _isSelectionMode

    private val _isListChanged = MutableStateFlow(false)
    val isListChanged: StateFlow<Boolean> = _isListChanged

    private val selectedItems: MutableList<ProductListItem> = mutableListOf()

    inner class ViewHolder(val binding: CardProductBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = CardProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        data?.get(position)?.let {
            bindData(it, holder.binding, position)
        }
    }

    override fun getItemCount(): Int = data?.size ?: 0

    fun addItems(products: List<ProductListItem>) {
        val previousSize = this.data?.size ?: 0
        this.data = this.data?.adds(products)
        notifyItemRangeInserted(previousSize, this.data?.size ?: 0)
    }

    private fun bindData(item: ProductListItem, bind: CardProductBinding, position: Int) {
        bind.selectedIcon.isVisible = isSelectionMode.value && selectedItems.contains(item)

        val firstVariant = item.variants?.firstOrNull()
        bind.price.text = if (firstVariant != null) "₹ ${firstVariant.price}" else ""
        bind.stock.text = if (firstVariant?.quantity ?: 0 > 0) "${firstVariant?.quantity} Left" else "Out of Stock"

        bind.price.isVisible = true
        bind.productName.text = item.name
        bind.productName2.text = item.name

        Glide.with(context)
            .load(item.thumbnail?.url.addImageBaseUrl())
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .placeholder(R.drawable.svg_docs_placeholder)
            .error(R.drawable.img_sample_product)
            .centerCrop()
            .into(bind.productImage)

        // Open Product Info
        bind.root.setOnClickListener {
            if (isSelectionMode.value) {
                toggleSelection(item, position)
            } else {
                if (context.isNetworkAvailable()) {
                    val intent = Intent(context, ProductInfoActivity::class.java).apply {
                        putExtra("pid", item.id.toString())
                    }
                    context.startActivity(intent)
                } else {
                    context.toastError(context.getString(R.string.check_network))
                }
            }
        }

        // Add to Cart
        bind.addToCartBtn.setOnClickListener {
            if (context.isNetworkAvailable()) {
                val intent = Intent(context, AddToCartActivity::class.java).apply {
                    putExtra("pid", item.id.toString())
                    firstVariant?.let { putExtra("vid", it.id) }
                }
                context.startActivity(intent)
            } else {
                context.showSnackbar(it, context.getString(R.string.check_network))
            }
        }

        // Strike-through price
        bind.strikePrice.text = "₹ ${firstVariant?.strike_price ?: ""}"
        bind.strikePrice.paintFlags = Paint.STRIKE_THRU_TEXT_FLAG

        // Long press to select multiple products
        bind.root.setOnLongClickListener {
            toggleSelection(item, position)
            true
        }
    }

    private fun toggleSelection(item: ProductListItem, position: Int) {
        lifecycleScope.launch {
            item.description = ProductWorker().getProductDescription(item.id) ?: ""
        }
        if (selectedItems.contains(item)) selectedItems.remove(item) else selectedItems.add(item)
        _isListChanged.value = true
        _isSelectionMode.value = selectedItems.isNotEmpty()
        notifyItemChanged(position)
    }
}
