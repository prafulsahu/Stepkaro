package com.socialsellers.stepkaro.adapters

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.Selections
import com.socialsellers.stepkaro.activity.globals.CollectionStaticActivity
import com.socialsellers.stepkaro.databinding.CardCollectionHomeBinding
import com.socialsellers.stepkaro.models.static_collection.CollectionResponse

class StaticCollectionAdapter(val data: CollectionResponse, val context: Context) :
    RecyclerView.Adapter<StaticCollectionAdapter.ViewHolder>() {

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

    override fun getItemCount() = data.data.size


    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bind = holder.binding
        val data =
            if (position in (data?.data?.indices ?: listOf(-2)))
                data?.data?.get(position)
            else null
        bind.cardCollection.setOnClickListener {
            Selections.selectedCollectionID = data?.id ?: 1
            val i = Intent(context, CollectionStaticActivity::class.java)
            context.startActivity(i)
        }
        bind.collectionName.text = data?.attributes?.tag
            ?: data?.attributes?.name ?: ("Collection - " /*+ getN(Random.nextInt(4))*/)
        bind.icon.setImageResource(R.drawable.ic_top_rated)
    }

    /*private fun getI(position: Int): Int = when (position) {
        0 -> R.drawable.ic_crown
        1 -> R.drawable.ic_trending
        2 -> android.R.drawable.checkbox_on_background
        3 ->
        else -> R.drawable.ic_top_rated
    }*/

    /*private fun getN(position: Int): CharSequence = when (position) {
        0 -> "Top Sellers"
        1 -> "Trending"
        2 -> "New Arrivals"
        3 -> "Top Rated"
        else -> "Collection"
    }*/

}