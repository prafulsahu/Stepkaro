package com.socialsellers.stepkaro.adapters.product

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.cardview.widget.CardView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.activity.globals.AddToCartActivity
import com.socialsellers.stepkaro.databinding.CardProductBinding
import com.socialsellers.stepkaro.models.product.all.ProductListItem
import com.socialsellers.stepkaro.utils.addImageBaseUrl
import com.socialsellers.stepkaro.utils.isNetworkAvailable
import com.socialsellers.stepkaro.utils.showSnackbar
import com.socialsellers.stepkaro.utils.toastWarning

class ProductAdapter3(
    val context: Context,
    val productData: MutableList<ProductListItem>,
    val onClick: (ProductListItem, CardView) -> Unit,
    val onLongClick: (ProductListItem, CardView) -> Unit
) : RecyclerView.Adapter<ProductAdapter3.ViewHolder>() {

    val selectedItems = mutableListOf<ProductListItem>()

    inner class ViewHolder(val binding: CardProductBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = CardProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = productData.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bind = holder.binding
        val item = productData[position]

        bind.selectedIcon.isVisible = selectedItems.contains(item)

        bind.productName.text = item.name
        bind.productName2.text = item.name

        if (!item.variants.isNullOrEmpty()) {
            bind.price.text = "₹ ${item.variants[0].price}"
            val totalStock = item.variants.sumOf { it.quantity }
            bind.stock.text = if (totalStock > 0) "$totalStock Left" else "Out of Stock"
            bind.strikePrice.text = "₹ ${item.variants[0].strike_price}"
        } else {
            bind.price.text = ""
            bind.stock.text = "Out of Stock"
            bind.strikePrice.text = "No Price Available"
        }

        bind.strikePrice.paintFlags = Paint.STRIKE_THRU_TEXT_FLAG

        Glide.with(context)
            .load(item.thumbnail?.url.addImageBaseUrl())
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .placeholder(R.drawable.ic_launcher_foreground)
            .error(R.drawable.broken_image)
            .into(bind.productImage)

        bind.addToCartBtn.setOnClickListener {
            if (context.isNetworkAvailable()) {
                val selectedVariant = item.variants?.firstOrNull()

                if (item.variants.isNullOrEmpty() || selectedVariant == null || selectedVariant.quantity <= 0) {
                    context.toastWarning("This product is out of stock.")
                    return@setOnClickListener
                }

                val i = Intent(context, AddToCartActivity::class.java)
                i.putExtra("pid", item.id.toString())
                i.putExtra("vid", selectedVariant.id)

                context.startActivity(i)
            } else {
                context.showSnackbar(it, context.getString(R.string.check_network))
            }
        }
        bind.root.setOnClickListener {
            onClick(item, bind.selectedIcon)
        }

        bind.root.setOnLongClickListener {
            onLongClick(item, bind.selectedIcon)
            true
        }
    }
}
