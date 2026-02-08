package com.socialsellers.stepkaro.adapters

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.activity.profile.OrdersActivity
import com.socialsellers.stepkaro.activity.profile.SharedProductsActivity
import com.socialsellers.stepkaro.activity.profile.WalletActivity
import com.socialsellers.stepkaro.databinding.CardProfileStatsBinding
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.MyUtils.hide
import com.socialsellers.stepkaro.utils.MyUtils.show

class StatsAdapter(val context: Context, val data:List<MyUtils.StatProfile>):RecyclerView.Adapter<StatsAdapter.ViewHolder>() {

    inner class ViewHolder(val binding:CardProfileStatsBinding):RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = CardProfileStatsBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = data[position]

        if (item.type == MyUtils.StatsType.LOADING) {
            holder.binding.value.hide()
            holder.binding.loading.show()
        } else {
            holder.binding.value.show()
            holder.binding.loading.hide()
        }


        holder.binding.tag.text = item.tag
        when (item.type) {
            MyUtils.StatsType.EARNING -> {
                holder.binding.value.text = "₹ ${item.value}"
                holder.binding.value.setTextColor(context.getColorStateList(R.color.earning))
                holder.binding.root.setOnClickListener {
                    context.startActivity(Intent(context, WalletActivity::class.java))
                }
                //#06a94d
            }

            MyUtils.StatsType.ORDER -> {
                holder.binding.value.text = item.value
                holder.binding.root.setOnClickListener {
                    context.startActivity(Intent(context, OrdersActivity::class.java))
                }
            }
            MyUtils.StatsType.SHARE ->{
                holder.binding.value.text = item.value
                holder.binding.root.setOnClickListener {
                    context.startActivity(Intent(context, SharedProductsActivity::class.java))
                }
            }

            else -> {
                holder.binding.value.text = "${item.value}"
            }
        }

    }

    override fun getItemCount() = data.size

}