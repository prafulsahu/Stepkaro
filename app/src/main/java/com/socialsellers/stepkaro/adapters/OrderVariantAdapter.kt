package com.socialsellers.stepkaro.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialsellers.stepkaro.databinding.ItemOrderVariantBinding
import com.socialsellers.stepkaro.models.order.single.OrderVariant

class OrderVariantAdapter(
    private val context: Context,
    private val items: List<OrderVariant>
) : RecyclerView.Adapter<OrderVariantAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemOrderVariantBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemOrderVariantBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val product = item.variant.product

        holder.binding.txtProductName.text = product.name
        holder.binding.txtVariant.text = "Variant: ${item.variant.name}"
        holder.binding.txtQuantity.text = "Qty: ${item.quantity}"
        holder.binding.txtPrice.text = "₹ ${item.price}"

        Glide.with(context)
            .load(product.thumbnail.url)
            .into(holder.binding.imgProduct)
    }

    override fun getItemCount(): Int = items.size
}
