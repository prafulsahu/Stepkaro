package com.socialsellers.stepkaro.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.databinding.ReturnRequestListAdapterBinding
import com.socialsellers.stepkaro.models.ReturnRequestListModal
import com.socialsellers.stepkaro.utils.ConstantVariable
import com.socialsellers.stepkaro.utils.DialogApp
import com.socialsellers.stepkaro.utils.addImageBaseUrl
import com.socialsellers.stepkaro.utils.chageUTC_ToLocalDate
import com.socialsellers.stepkaro.utils.returnRequestStatus
import java.util.LinkedList

class ReturnRequestAdapter (val mContext: Context, val data: LinkedList<ReturnRequestListModal>) :
    RecyclerView.Adapter<ReturnRequestAdapter.ViewHolder>() {

    inner class ViewHolder(var binding: ReturnRequestListAdapterBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ReturnRequestListAdapterBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = data[position]

        if(!item.order_product.product_variant.product.thumbnail.url.isNullOrEmpty())
            Picasso.get()
            .load(item.order_product.product_variant.product.thumbnail.url.addImageBaseUrl())
            .into(holder.binding.imvPhoto)

        holder.binding.txtOrderId.text = "#" + item.order_product.order.slug
        holder.binding.txtDate.text = mContext.chageUTC_ToLocalDate(
            ConstantVariable.dateFormaterServer,
            item.createdAt,
            ConstantVariable.shiprocketDateFormaterConvert
        )
        holder.binding.txtName.text=item.order_product.product_variant.product.name
        holder.binding.txtPrice.text="₹ "+item.order_product.order_price
        holder.binding.txtVariantValue.text=item.order_product.product_variant.name
        holder.binding.txtQuantityValue.text=item.order_product.quantity.toString()+" Item"
        holder.binding.txtStatus.text = item.status

        holder.binding.txtStatus.setTextColor(mContext.resources.getColor(R.color.black))
        if(!item.status.isNullOrEmpty()) {
            if (item.status.equals(mContext.returnRequestStatus()[1], true))
                holder.binding.txtStatus.setTextColor(mContext.resources.getColor(R.color.black))
            else if (item.status.equals(mContext.returnRequestStatus()[2], true))
                holder.binding.txtStatus.setTextColor(mContext.resources.getColor(R.color.green_700))
            else if (item.status.equals(mContext.returnRequestStatus()[3], true))
                holder.binding.txtStatus.setTextColor(mContext.resources.getColor(R.color.red))
            else if (item.status.equals(mContext.returnRequestStatus()[4], true))
                holder.binding.txtStatus.setTextColor(mContext.resources.getColor(R.color.blue_main))
        }

        holder.binding.mainCard.setOnClickListener{
            if(!item.note.isNullOrEmpty())
                DialogApp.alertDialog(mContext,mContext.getString(R.string.issue_note),item.note)
        }
    }

    override fun getItemCount() = data.size

}