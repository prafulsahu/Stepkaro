package com.socialsellers.stepkaro.adapters.product

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.activity.ProductInfoActivity
import com.socialsellers.stepkaro.databinding.CardWishProductBinding
import com.socialsellers.stepkaro.models.product.all.ProductListItem
import com.socialsellers.stepkaro.utils.addImageBaseUrl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class WishListAdapter(private val data: List<ProductListItem>, val context: Context) :
    RecyclerView.Adapter<WishListAdapter.ViewHolder>() {


    var _isSelectionMode: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isSelectionMode: StateFlow<Boolean> = _isSelectionMode

    var _isListChanged: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isListChanged: StateFlow<Boolean> = _isListChanged

    var selectedItems: MutableList<ProductListItem> = mutableListOf()


    inner class ViewHolder(val binding: CardWishProductBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            CardWishProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val bind = holder.binding
        val item = data[position]

        bind.selectedIcon.isVisible = _isSelectionMode.value && selectedItems.contains(item)

        bind.wishName.text = item.name
        if (!item.variants.isNullOrEmpty()) {
            bind.wishPrice.text = "₹ ${item.variants[0].price}"
            var totalStock = 0
            item?.variants?.forEach {
                totalStock += it.quantity
            }
            bind.wishStock.text = "Left $totalStock"
        }

        Glide.with(context)
            .load(item?.thumbnail?.formats?.thumbnail?.url.addImageBaseUrl())
            .placeholder(R.mipmap.ic_launcher_foreground)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .into(bind.wishImage)

//        Picasso.get()
//            .load(item?.thumbnail?.formats?.thumbnail?.url.addImageBaseUrl())
//            .into(bind.wishImage)

        bind.root.setOnClickListener {
            if (_isSelectionMode.value) {
                //Select Item
                if (selectedItems.contains(item)) {
                    selectedItems.remove(item)
                    _isListChanged.value = true
                } else {
                    selectedItems.add(item)
                    _isListChanged.value = true
                }
                if (selectedItems.isEmpty()) {
                    _isSelectionMode.value = false
                }

                notifyItemChanged(position)
            } else {
                val intent = Intent(context, ProductInfoActivity::class.java)
                intent.putExtra("pid", "${item.id}")
                context.startActivity(intent)
            }
        }

        bind.root.setOnLongClickListener {
            selectedItems.add(item)
            _isSelectionMode.value = true
            _isListChanged.value = true
            notifyItemChanged(position)
            true
        }

    }

    override fun getItemCount() = data.size
}