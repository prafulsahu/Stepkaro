package com.socialsellers.stepkaro.adapters.home


import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.graphics.Paint
import android.util.DisplayMetrics
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.cardview.widget.CardView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.Temp
import com.socialsellers.stepkaro.activity.globals.AddToCartActivity
import com.socialsellers.stepkaro.databinding.CardProductBinding
import com.socialsellers.stepkaro.models.product.all.ProductListItem
import com.socialsellers.stepkaro.utils.MyUtils.show
import com.socialsellers.stepkaro.utils.addImageBaseUrl
import com.socialsellers.stepkaro.utils.isNetworkAvailable
import com.socialsellers.stepkaro.utils.showSnackbar


class HomeProductAdapter(
    val context: Activity,
    val productData: MutableList<ProductListItem>,
    val onClick: (ProductListItem, CardView) -> Unit,
    val onLongClick: (ProductListItem, CardView) -> Unit
) :
    RecyclerView.Adapter<HomeProductAdapter.ProductViewHolder>() {

    override fun getItemCount(): Int {
        return productData.size
    }

    class ProductViewHolder(val binding: CardProductBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val bind = CardProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(bind)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val displayMetrics = DisplayMetrics()
        context.windowManager.defaultDisplay.getMetrics(displayMetrics)
        val deviceWidth = displayMetrics.widthPixels

        val spanCount = Temp.storeSettings?.data?.product_list_span_mobile ?: 2

//        val cardWidth = deviceWidth / spanCount - 4
//        val cardHeight = deviceWidth / spanCount - 4 + 20
//
//        // Create layout params for the CardView
//        val layoutParams = ViewGroup.LayoutParams(cardWidth, cardHeight)

//        holder.binding.root.layoutParams = ViewGroup.LayoutParams(layoutParams)

        val bind = holder.binding
        Log.d("HomeProductAdapter", "bindData: $productData")
        if (productData.isNotEmpty()) {
            bind.rating.rating = (productData[position].rating ?: 5.0).toFloat()
            bind.selectedIcon.isVisible = false
            val item = productData[position]
            if (!item.variants.isNullOrEmpty()) {
                bind.price.text = "₹ ${item?.variants?.get(0)?.price}"
                val totalStock = item?.variants?.sumOf { it.quantity } ?: 0
                if (totalStock > 0) bind.stock.text = "$totalStock Left"
                else bind.stock.text = "0ut of Stock"
            } else {
                bind.price.text = ""
                bind.stock.text = "0ut of Stock"
            }


//            bind.price.isVisible = storeSettings?.data?.is_pricing_enabled ?: true
            bind.price.show()
            bind.productName.text = item?.name
            bind.productName2.text = item?.name

            Glide.with(context.baseContext).load(item?.thumbnail?.url.addImageBaseUrl())
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(com.denzcoskun.imageslider.R.drawable.default_loading)
                .error(R.drawable.broken_image)
                .into(bind.productImage)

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
            bind.root.setOnClickListener {
                onClick(item, bind.selectedIcon)
            }

            bind.root.setOnLongClickListener {
                onLongClick(item, bind.selectedIcon)
                true
            }

            if (!item.variants.isNullOrEmpty()) {
                bind.strikePrice.text = "₹ ${item.variants[0].strike_price}"
            } else {
                bind.strikePrice.text = "₹ 0"
            }
            bind.strikePrice.paintFlags = Paint.STRIKE_THRU_TEXT_FLAG


        }
    }
}