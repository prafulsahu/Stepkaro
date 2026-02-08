package com.socialsellers.stepkaro.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.databinding.MyEnquiresListAdapterBinding
import com.socialsellers.stepkaro.models.DataMyEnquires
import com.socialsellers.stepkaro.utils.ConstantVariable
import com.socialsellers.stepkaro.utils.DialogApp
import com.socialsellers.stepkaro.utils.addImageBaseUrl
import com.socialsellers.stepkaro.utils.chageUTC_ToLocalDate
import java.util.LinkedList

class MyEnquiresAdapter (val mContext: Context, val data: LinkedList<DataMyEnquires>) :
    RecyclerView.Adapter<MyEnquiresAdapter.ViewHolder>() {

    inner class ViewHolder(var binding: MyEnquiresListAdapterBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = MyEnquiresListAdapterBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = data[position]

        if(!item.product.thumbnail.url.isNullOrEmpty())
            Picasso.get()
            .load(item.product.thumbnail.url.addImageBaseUrl())
            .into(holder.binding.imvPhoto)

        holder.binding.txtDate.text = mContext.chageUTC_ToLocalDate(
            ConstantVariable.dateFormaterServer,
            item.createdAt,
            ConstantVariable.shiprocketDateFormaterConvert
        )
        holder.binding.txtName.text=item.product.name
        holder.binding.txtQuantityValue.text=item.quantity.toString()+" Item"
        holder.binding.txtNote.text = item.consumer_note

        holder.binding.mainCard.setOnClickListener{
            if(!item.consumer_note.isNullOrEmpty())
                DialogApp.alertDialog(mContext,mContext.getString(R.string.enquires_note),item.consumer_note)
        }
    }

    override fun getItemCount() = data.size

}