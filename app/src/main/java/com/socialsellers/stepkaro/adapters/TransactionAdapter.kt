package com.socialsellers.stepkaro.adapters

import android.text.format.DateUtils.formatDateTime
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.databinding.CardTransactionBinding
import com.socialsellers.stepkaro.models.transactions.TransactionsData
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class TransactionAdapter(val data: List<TransactionsData>) :
    RecyclerView.Adapter<TransactionAdapter.ViewHolder>() {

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

        bind.txnID.text = "#${item.txn_id}"
        bind.txnAmount.text = item.amount.toString()
        bind.txnPurpose.text = item.purpose
        bind.dateAndTime.text = formatDateTime(item.createdAt)

        if (item.mode == "MONEY") {
            bind.txnMode.setImageResource(R.drawable.ic_inr_rupee)
        } else if (item.mode == "WALLET") {
            bind.txnMode.setImageResource(R.drawable.ic_gold_coin)
        }

        if (item.txn_type == "DEBIT") {
            bind.txnType.setImageResource(R.drawable.svg_debit)
        } else if (item.txn_type == "CREDIT") {
            bind.txnType.setImageResource(R.drawable.svg_credit)
        }


    }

    fun formatDateTime(input: String): String {
        val instant = Instant.parse(input)
        val formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy HH:mm")
            .withZone(ZoneId.systemDefault())
        return formatter.format(instant)
    }

}