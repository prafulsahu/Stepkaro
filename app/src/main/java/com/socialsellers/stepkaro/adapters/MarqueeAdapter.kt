package com.socialsellers.stepkaro.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.socialsellers.stepkaro.databinding.MarqueeCardBinding
import com.socialsellers.stepkaro.models.marquee.MarqueeData

class MarqueeAdapter(val context: Context, val data: List<MarqueeData>) :
    RecyclerView.Adapter<MarqueeAdapter.MViewHolder>() {
    class MViewHolder(val bind: MarqueeCardBinding) : RecyclerView.ViewHolder(bind.root) {

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MViewHolder {
        val bind = MarqueeCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MViewHolder(bind)
    }

    override fun onBindViewHolder(holder: MViewHolder, position: Int) {
        val bind = holder.bind
        Glide.with(context).load(data[position].image.url).diskCacheStrategy(DiskCacheStrategy.ALL)
            .into(bind.img)

    }

    override fun getItemCount(): Int {
        return data.size
    }
}