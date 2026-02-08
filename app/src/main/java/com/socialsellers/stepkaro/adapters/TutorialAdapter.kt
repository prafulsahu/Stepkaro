package com.socialsellers.stepkaro.adapters

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import com.socialsellers.stepkaro.api.ApiInstance.DOMAIN
import com.socialsellers.stepkaro.databinding.CardTutorialBinding
import com.socialsellers.stepkaro.models.tutorials.TutorialItem

class TutorialAdapter(val data: List<TutorialItem>, val context: Context) :
    RecyclerView.Adapter<TutorialAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: CardTutorialBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val bind = CardTutorialBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(bind)
    }

    override fun getItemCount() = data.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bind = holder.binding
        val item = data[position]



        val thumbnail = item.attributes.thumbnail.data.attributes.url
        val name = item.attributes.name
        val desc = item.attributes.description
        val link = item.attributes.video_url


        bind.name.text = name
        bind.desc.text = desc

        Picasso.get().load(DOMAIN + thumbnail).into(bind.thumbnail)

        bind.playBtn.setOnClickListener {
            val i = Intent(Intent.ACTION_VIEW)
            i.data = Uri.parse(link)
            context.startActivity(i)
        }

    }


}