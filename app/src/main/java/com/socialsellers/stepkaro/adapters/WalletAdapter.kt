package com.socialsellers.stepkaro.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.databinding.CardTransactionBinding
import com.socialsellers.stepkaro.models.transactions.TransactionsData
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class WalletAdapter(val data: List<TransactionsData>, val context: Context) :
    RecyclerView.Adapter<WalletAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: CardTransactionBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val bind =
            CardTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(bind)
    }

    override fun getItemCount() = data.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val bind = holder.binding
        val item = data[position]

        if (item.mode == "WALLET") {
            bind.txnMode.setImageResource(R.drawable.ic_wallet)
//            bind.txnMode.setColorFilter(context.getColor(R.color.black))
        } else {
            bind.txnMode.setImageResource(R.drawable.ic_gold_coin)
        }

        if (item.txn_type == "CREDIT") {
            bind.txnType.setImageResource(R.drawable.svg_credit)
        } else {
            bind.txnType.setImageResource(R.drawable.svg_debit)
        }

        bind.txnID.text = "#${item.txn_id}"

        bind.txnPurpose.text = item.purpose

        bind.txnAmount.text = item.amount.toString()
        bind.dateAndTime.text = formatDateTime(item.createdAt)


        if (item.mode == "MONEY") {
            bind.txnMode.setImageResource(R.drawable.ic_inr_rupee)
        } else if (item.mode == "WALLET") {
            bind.txnMode.setImageResource(R.drawable.ic_gold_coin)
        }

    }

    fun formatDateTime(input: String): String {
        val instant = Instant.parse(input)
        val formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy HH:mm")
            .withZone(ZoneId.systemDefault())
        return formatter.format(instant)
    }


}