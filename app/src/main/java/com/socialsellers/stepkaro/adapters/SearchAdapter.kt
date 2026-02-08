package com.socialsellers.stepkaro.adapters

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.activity.ProductInfoActivity
import com.socialsellers.stepkaro.activity.globals.AddToCartActivity
import com.socialsellers.stepkaro.databinding.CardProductBinding
import com.socialsellers.stepkaro.models.product.all.ProductListItem
import com.socialsellers.stepkaro.utils.addImageBaseUrl
import com.socialsellers.stepkaro.utils.hideKeyboard
import com.socialsellers.stepkaro.utils.isNetworkAvailable
import com.socialsellers.stepkaro.utils.showSnackbar
import com.socialsellers.stepkaro.utils.toastError
import java.util.LinkedList

class SearchAdapter(private val data: LinkedList<ProductListItem>, val mContext: Context) :
    RecyclerView.Adapter<SearchAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: CardProductBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = CardProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = data?.get(position)

        holder.binding.selectedIcon.isVisible = false
        holder.binding.productName2.text = item?.name
        if (!item?.thumbnail?.url.isNullOrEmpty()) {
            Picasso.get()
                .load(item?.thumbnail?.url.addImageBaseUrl())
                .into(holder.binding.productImage)
        }

        if (!item?.variants.isNullOrEmpty()) {
            holder.binding.price.text =
                "₹ ${item?.variants?.get(0)!!.price}"

            var totalStock = 0
            item?.variants?.forEach {
                totalStock += it.quantity
            }
            holder.binding.stock.text = "$totalStock Left"
            holder.binding.stock.isVisible = true
        }

        holder.binding.addToCartBtn.setOnClickListener {
            if (mContext.isNetworkAvailable()) {
                val i = Intent(mContext, AddToCartActivity::class.java)
                i.putExtra("pid", item?.id.toString())
                if (!item?.variants.isNullOrEmpty()) {
                    i.putExtra("vid", item?.variants?.get(0)?.id ?: "")
                }
                mContext.startActivity(i)
            } else mContext.showSnackbar(it, mContext.getString(R.string.check_network))
        }

        holder.binding.root.setOnClickListener {
            if (mContext.isNetworkAvailable()) {
                mContext.hideKeyboard(it)
                val intent = Intent(mContext, ProductInfoActivity::class.java)
                intent.putExtra("pid", item?.id.toString())
                mContext.startActivity(intent)
            } else mContext.toastError(
                mContext.getString(R.string.check_network)
            )
        }
    }

    override fun getItemCount() = data!!.size

}