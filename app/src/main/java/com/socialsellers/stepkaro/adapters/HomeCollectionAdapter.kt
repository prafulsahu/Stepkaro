package com.socialsellers.stepkaro.adapters

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.Selections
import com.socialsellers.stepkaro.activity.globals.CollectionActivity
import com.socialsellers.stepkaro.databinding.CardCollectionHomeBinding
import com.socialsellers.stepkaro.models.collection_static.Datum
import com.squareup.picasso.Picasso
import kotlin.random.Random

class HomeCollectionAdapter(val data: List<Datum>?, val context: Context) :
    RecyclerView.Adapter<HomeCollectionAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: CardCollectionHomeBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = CardCollectionHomeBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount() = data?.size ?: 0


    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bind = holder.binding
        val data = if (data?.indices?.contains(position) == true) data[position] else null
        bind.cardCollection.setOnClickListener {
            Selections.selectedCollectionID = data?.id
            val i = Intent(context, CollectionActivity::class.java)
            context.startActivity(i)
        }
        bind.collectionName.text = data?.tag ?: data?.name
                ?: ("Collection - " + getN(Random.nextInt(4)))
        var url = data?.thumbnail?.url
        if (url.isNullOrEmpty()) {
            bind.icon.setImageResource(getI(position))
            bind.icon.imageTintList = ColorStateList.valueOf(context.getColor(R.color.client_color))
        } else {
            bind.icon.imageTintList = null
            Picasso.get().load(url).into(bind.icon)
        }
    }

    private fun getI(position: Int): Int = when (position) {
        0 -> R.drawable.ic_crown
        1 -> R.drawable.ic_trending
        2 -> android.R.drawable.checkbox_on_background
        3 -> R.drawable.ic_top_rated
        else -> R.drawable.ic_top_rated
    }

    private fun getN(position: Int): CharSequence = when (position) {
        0 -> "Top Sellers"
        1 -> "Trending"
        2 -> "New Arrivals"
        3 -> "Top Rated"
        else -> "Collection"
    }

}
