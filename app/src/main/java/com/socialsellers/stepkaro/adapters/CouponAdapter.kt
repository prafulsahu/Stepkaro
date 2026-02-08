package com.socialsellers.stepkaro.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.socialsellers.stepkaro.databinding.CouponCardBinding
import com.socialsellers.stepkaro.models.product.one.coupon.Coupon
import com.socialsellers.stepkaro.utils.MyUtils.hide
import com.socialsellers.stepkaro.utils.MyUtils.show

class CouponAdapter(val data: List<Coupon>,val activeCoupon: Coupon? = null,val onClick: (Coupon)-> Unit={}) : RecyclerView.Adapter<CouponAdapter.ViewHolder>() {
    class ViewHolder(val bind: CouponCardBinding) : RecyclerView.ViewHolder(bind.root)


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            CouponCardBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = data[position]
        if (activeCoupon != null && activeCoupon?.id == item.id) {
            holder.bind.active.show()
            holder.bind.inactive.hide()
            holder.bind.activeMessage.text = item.message
            holder.bind.activeCode.text = item.coupon_code
        } else {
            holder.bind.inactive.show()
            holder.bind.active.hide()
            holder.bind.inactiveMessage.text = item.message
            holder.bind.inactiveCode.text = item.coupon_code
        }
        holder.bind.root.setOnClickListener {
            onClick(item)
            notifyItemChanged(position)
        }
    }

    override fun getItemCount(): Int = data.size

}