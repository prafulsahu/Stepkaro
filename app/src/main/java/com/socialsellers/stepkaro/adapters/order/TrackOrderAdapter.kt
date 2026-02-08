package com.socialsellers.stepkaro.adapters.order

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.socialsellers.stepkaro.databinding.TrackOrderAdapterBinding
import com.socialsellers.stepkaro.models.order.listing.ShipmentTrackActivity
import com.socialsellers.stepkaro.utils.ConstantVariable
import com.socialsellers.stepkaro.utils.changeDateFormate
import java.util.LinkedList

class TrackOrderAdapter(val context: Context, val data: LinkedList<ShipmentTrackActivity>) :
    RecyclerView.Adapter<TrackOrderAdapter.ViewHolder>() {

    inner class ViewHolder(var binding: TrackOrderAdapterBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = TrackOrderAdapterBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = data[position]

        holder.binding.txtOrderStatus.text=item.activity
        if(!item.location.isNullOrEmpty())
            holder.binding.txtLocation.text=item.location
        if(!item.date.isNullOrEmpty())
            holder.binding.txtDate.text=context.changeDateFormate(
                ConstantVariable.shiprocketDateFormaterServer,
                item.date,
                ConstantVariable.shiprocketDateFormaterConvert
            )

        holder.binding.line.visibility= View.VISIBLE
        if(position==data.size-1)
            holder.binding.line.visibility= View.GONE
    }

    override fun getItemCount() = data.size

}