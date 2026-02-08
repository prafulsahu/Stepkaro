package com.socialsellers.stepkaro.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import com.socialsellers.stepkaro.databinding.CardPlansBinding
import com.socialsellers.stepkaro.models.plan.PlansItem
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.addImageBaseUrl

class OldDesignPlansAdapter(
    val data: List<PlansItem>,
    val context: Context,
    val action: ((planId: String) -> Unit)
) :
    RecyclerView.Adapter<OldDesignPlansAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: CardPlansBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val bind = CardPlansBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(bind)
    }

    override fun getItemCount() = data.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bind = holder.binding
        val item = data[position]
        val att = item.planAttributes

        bind.name.text = att.name
        bind.daysCount.text = "/ ${att.days} Days."
        bind.description.text = att.description

        bind.price.text = "₹ ${item.planAttributes.price}"

        MyUtils.setTextAndDrawable(context, bind.premiumPricing, att.premium_pricing)
        MyUtils.setTextAndDrawable(context, bind.prepaidOrders, att.prepaid_allowed)
        MyUtils.setTextAndDrawable(context, bind.codOrders, att.cod_allowed)
        att.thumbnail?.data?.attributes?.url?.let { url ->
            val image = url.addImageBaseUrl()
            Picasso.get()
                .load(image)
                .into(bind.coverImage)
        }
        bind.buyBtn.setOnClickListener {
            action(item.id.toString())
        }

    }

}