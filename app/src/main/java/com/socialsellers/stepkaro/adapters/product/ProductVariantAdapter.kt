package com.socialsellers.stepkaro.adapters.product

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.Temp
import com.socialsellers.stepkaro.databinding.CardVariantBinding
import com.socialsellers.stepkaro.models.product.one.ProductVariant
import com.socialsellers.stepkaro.utils.MyUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ProductVariantAdapter(private val data: List<ProductVariant>, val context: Context) :
    RecyclerView.Adapter<ProductVariantAdapter.ViewHolder>() {

    private var _selectedVariant: MutableStateFlow<ProductVariant?> = MutableStateFlow(null)
    val selectedVariant: StateFlow<ProductVariant?> = _selectedVariant

    inner class ViewHolder(val binding: CardVariantBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = CardVariantBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount() = data.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bind = holder.binding
        val item = data[position]

        bind.variantName.text = item.name

        val isPricingEnabled = Temp.storeSettings?.data?.is_pricing_enabled == true
        bind.variantPrice.isVisible = isPricingEnabled

        if (isPricingEnabled) {
            bind.variantPrice.text = "₹ ${item.price}"
        } else {
            bind.variantPrice.text = ""
        }

        bind.variantStock.text = if (item.quantity == 0) {
            "Out of\nStock"
        } else {
            "${item.quantity} Left"
        }

        if (selectedVariant.value != null && selectedVariant.value == item) {
            //Stroke 1.5dp (green) & icon visible
            val strokeColor = ContextCompat.getColor(context, R.color.client_color)
            bind.variantCardView.strokeColor = strokeColor
            bind.selectedIcon.isVisible = true

        } else {
            //Stroke 0.5dp (black 30) & icon invisible
            val strokeColor = ContextCompat.getColor(context, R.color.black_30)
            bind.variantCardView.strokeColor = strokeColor
            bind.selectedIcon.isVisible = false
        }

        bind.variantCardView.setOnClickListener {
            if (item.quantity > 0) {
                _selectedVariant.value = item
                notifyDataSetChanged()
            } else
                MyUtils.toastError(context, "Quantity can not be Zero. Minimum is 1.")
        }

    }

    fun selectVariant(vid: Int) {
        val item = data.find { it.id == vid }
        _selectedVariant.value = item
    }

}

