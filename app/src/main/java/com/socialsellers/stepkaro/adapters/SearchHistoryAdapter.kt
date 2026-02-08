package com.socialsellers.stepkaro.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.databinding.CardSearchHistoryBinding
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.isNetworkAvailable
import com.socialsellers.stepkaro.utils.toastError

class SearchHistoryAdapter(
    val data: MutableList<String>,
    val context: Context,
    val showSearchHistoryData: () -> Unit,
    val searchFromHistory: (String) -> Unit
):RecyclerView.Adapter<SearchHistoryAdapter.SearchHolder>() {

    inner class SearchHolder(val binding:CardSearchHistoryBinding):RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchHolder {
        val binding = CardSearchHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SearchHolder(binding)
    }

    override fun getItemCount() = data.size

    override fun onBindViewHolder(holder: SearchHolder, position: Int) {
        val item = data[position]
        holder.binding.searchKey.text = item
        holder.binding.deleteIcon.setOnClickListener {
            DataStore(context).deleteSearchHistory(item)
            data.remove(item)
            notifyDataSetChanged()
            if(data.isNullOrEmpty())
                showSearchHistoryData()
        }

        holder.binding.searchKey.setOnClickListener {
            if(context.isNetworkAvailable())
                searchFromHistory(holder.binding.searchKey.text.toString().trim())
            else
                context.toastError(context.getString(R.string.check_network))
        }
    }

}