package com.socialsellers.stepkaro.adapters.order

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.activity.OrderInformationActivity
import com.socialsellers.stepkaro.activity.profile.OrderDetailsNewActivity
import com.socialsellers.stepkaro.databinding.CardOrderBinding
import com.socialsellers.stepkaro.models.order.OrderGroupUI
import com.socialsellers.stepkaro.models.order.listing.newOrderRes.OrderListingNewData
import com.socialsellers.stepkaro.utils.ConstantVariable
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.addImageBaseUrl
import com.socialsellers.stepkaro.utils.chageUTC_ToLocalDate
import com.socialsellers.stepkaro.utils.isNetworkAvailable
import java.util.LinkedList

class OrderAdapter(
    val context: Context,
//    val data: LinkedList<OrderListingNewData>
    val data: MutableList<OrderGroupUI>
) :
    RecyclerView.Adapter<OrderAdapter.ViewHolder>() {

    inner class ViewHolder(var binding: CardOrderBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = CardOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }
    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bind = holder.binding
        val item = data[position]

        Glide.with(context)
            .load(item.thumbnailUrl?.addImageBaseUrl())
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .into(bind.imvPhoto)

        bind.txtOrderId.text = "#${item.orderId}"

        bind.txtDate.text = context.chageUTC_ToLocalDate(
            ConstantVariable.dateFormaterServer,
            item.createdAt,
            ConstantVariable.shiprocketDateFormaterConvert
        )

        // ✅ SHOW TOTAL ITEMS (not quantity)
        bind.txtQuantityValue.text = "${item.itemCount} Items"

        // ✅ SHOW TOTAL AMOUNT
        bind.txtPrice.text = "₹ ${item.totalAmount}"

        bind.txtStatus.text = item.paymentMode ?: ""

        bind.mainCard.setOnClickListener {
            if (context.isNetworkAvailable()) {
                context.startActivity(
                    Intent(context, OrderInformationActivity::class.java)
                        .putExtra("order_id", item.orderId.toString())
//                    Intent(context, OrderDetailsNewActivity::class.java)
//                        .putExtra("order_id", item.orderId.toString())


                )
            } else {
                MyUtils.toastInfo(context, context.getString(R.string.check_network))
            }
        }
    }


//    @SuppressLint("SetTextI18n")
//    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
//        val bind = holder.binding
//        val item = data[position]
//
//        Glide.with(context)
//            .load(item?.variant?.product?.thumbnail?.url.addImageBaseUrl())
//            .diskCacheStrategy(DiskCacheStrategy.ALL)
//            .into(bind.imvPhoto)
//
////
////        Picasso.get()
////            .load(item?.variant?.product?.thumbnail?.url.addImageBaseUrl())
////            .into(bind.imvPhoto)
//
//        bind.txtOrderId.text = "#" + item.OrderId
//        holder.binding.txtDate.text = context.chageUTC_ToLocalDate(
//            ConstantVariable.dateFormaterServer,
//            item.createdAt,
//            ConstantVariable.shiprocketDateFormaterConvert
//        )
//        bind.txtName.text = item.variant?.name ?: "No Variant"
//        bind.txtVariantValue.text = item.variant?.name ?: "N/A"
//        bind.txtPrice.text = "₹ " + item.price.toString()
//        bind.txtQuantityValue.text = item.quantity.toString() + " Item"
//        bind.txtStatus.text = item.payment_mode
//
//        bind.mainCard.setOnClickListener {
//            if (context.isNetworkAvailable()) {
////                context.toastInfo("Will be implemented")
//                context.startActivity(
//                    Intent(context, OrderDetailsNewActivity::class.java).putExtra(
//                        "order_id", item.id.toString()
//                    )
//                )
//            } else
//                MyUtils.toastInfo(context, context.getString(R.string.check_network))
//        }
//    }

    override fun getItemCount() = data.size

}