package com.socialsellers.stepkaro.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import com.socialsellers.stepkaro.databinding.CardNotificationBinding
import com.socialsellers.stepkaro.models.user.notification.NotificationItem
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.addImageBaseUrl

class NotificationAdapter(private val data: List<NotificationItem>): RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: CardNotificationBinding):RecyclerView.ViewHolder(binding.root){

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = CardNotificationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val bind  = holder.binding
        val item = data[position]

        bind.title.text = item.title
        bind.description.text = item.description

        bind.date.text = MyUtils.dateFormatter(item.createdAt)

        if (item.image == null){
            bind.imageCard.isVisible = false
        }else{
            bind.imageCard.isVisible = true
            Picasso.get()
                .load(item.image.url.addImageBaseUrl())
                .into(bind.image)
        }

    }


    override fun getItemCount()= data.size
}