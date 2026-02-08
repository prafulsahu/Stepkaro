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

class ProductAdapter constructor(
    private var data: List<ProductListItem>?,
    val context: Context,
    val lifecycleScope: LifecycleCoroutineScope
) : RecyclerView.Adapter<ProductAdapter.ViewHolder>() {

    var _isSelectionMode: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isSelectionMode: StateFlow<Boolean> = _isSelectionMode

    var _isListChanged: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isListChanged: StateFlow<Boolean> = _isListChanged

    var selectedItems: MutableList<ProductListItem> = mutableListOf()

    inner class ViewHolder(val binding: CardProductBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = CardProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if (data != null && position < data!!.size) {
            data!![position]?.let {
                setData(it, holder.binding, position)
            }
        }
    }



    private fun changeSelection(item: ProductListItem?, position: Int) {
        lifecycleScope.launch {
            item?.id?.let {
                item?.description = ProductWorker().getProductDescription(it) ?: ""
            }
        }
        if (selectedItems.contains(item)) selectedItems.remove(item)
        else selectedItems.add(item!!)
        _isListChanged.value = true
        if (selectedItems.isNullOrEmpty()) _isSelectionMode.value = false
        notifyItemChanged(position)
    }

    override fun getItemCount() = data?.size ?: 0
    fun addItems(products: List<ProductListItem>) {
        val previousPoint = this.data?.size ?: 0
        this.data = this.data?.adds(products)
        notifyItemRangeInserted(previousPoint, this.data?.size ?: 0)
    }

    fun setData(
        item: ProductListItem, bind: CardProductBinding, position: Int
    ) {
        bind.selectedIcon.isVisible =
            isSelectionMode.value && selectedItems.contains(item)
        if (!item?.variants.isNullOrEmpty()) {
            bind.price.text = "₹ ${item?.variants?.get(0)?.price}"
            val totalStock = item?.variants?.sumOf { it.quantity } ?: 0
            if (totalStock > 0) bind.stock.text = "$totalStock Left"
            else bind.stock.text = "0ut of Stock"
        } else {
            bind.price.text = ""
            bind.stock.text = "0ut of Stock"
        }


//        bind.price.isVisible =
//            Temp.storeSettings?.data?.is_pricing_enabled ?: false

        bind.price.isVisible = true

        bind.productName.text = item.name
        bind.productName2.text = item.name

        Glide.with(context)
            .load(item?.thumbnail?.url.addImageBaseUrl())
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .placeholder(R.drawable.ic_launcher_foreground)
            .into(bind.productImage)

        bind.root.setOnClickListener {
            if (isSelectionMode.value) {
                changeSelection(item, position)
            } else {
                if (context.isNetworkAvailable()) {
                    val intent = Intent(context, ProductInfoActivity::class.java)
                    intent.putExtra("pid", "${item!!.id}")
                    context.startActivity(intent)
                } else context.toastError(context.getString(R.string.check_network))
            }
        }

        bind.addToCartBtn.setOnClickListener {
            if (context.isNetworkAvailable()) {
                val i = Intent(context, AddToCartActivity::class.java)
                i.putExtra("pid", item.id.toString())
                if (!item.variants.isNullOrEmpty()) {
                    i.putExtra("vid", item.variants[0].id)
                }
                context.startActivity(i)
            } else context.showSnackbar(it, context.getString(R.string.check_network))
        }

        if (!item.variants.isNullOrEmpty()) {
            bind.strikePrice.text = "₹ ${item.variants[0].strike_price}"
        } else {
            bind.strikePrice.text = "₹ 0"
        }

        bind.strikePrice.paintFlags = Paint.STRIKE_THRU_TEXT_FLAG

        bind.root.setOnLongClickListener {
            if (isSelectionMode.value) {
                changeSelection(item, position)
            } else {
                selectedItems.add(item!!)
                _isSelectionMode.value = true
                _isListChanged.value = true
                notifyItemChanged(position)
            }
            true
        }
    }
}
