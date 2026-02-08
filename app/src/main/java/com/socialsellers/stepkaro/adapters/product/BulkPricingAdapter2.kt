package com.socialsellers.stepkaro.adapters.product

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.socialsellers.stepkaro.databinding.CardBulkPricingBinding
import com.socialsellers.stepkaro.models.variant.selectedListing.BulkPricingItem

class BulkPricingAdapter2(val data:List<BulkPricingItem>):RecyclerView.Adapter<BulkPricingAdapter2.ViewHolder>() {

    inner class ViewHolder(val binding: CardBulkPricingBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            CardBulkPricingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount() = data.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bind = holder.binding
        val item = data[position]

        bind.price.text = "₹ ${item.price}"
        bind.range.text = "${item.from} - ${item.to}"
    }
}