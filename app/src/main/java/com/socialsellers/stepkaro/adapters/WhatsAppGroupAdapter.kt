package com.socialsellers.stepkaro.adapters

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.socialsellers.stepkaro.databinding.CardWhatsappGroupBinding
import com.socialsellers.stepkaro.models.whatsapp_group.WhatsAppGroupItem
import com.socialsellers.stepkaro.utils.MyUtils


class WhatsAppGroupAdapter(val data: List<WhatsAppGroupItem>, val context: Context) :
    RecyclerView.Adapter<WhatsAppGroupAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: CardWhatsappGroupBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            CardWhatsappGroupBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount() = data.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val item = data[position]
        val bind = holder.binding

        bind.groupName.text = item.attributes.name

        bind.cardWp.setOnClickListener {
            try {
                val i = Intent(Intent.ACTION_VIEW)
                i.data = Uri.parse(item.attributes.url)
                context.startActivity(i)
            } catch (e: Exception) {
                e.printStackTrace()
                MyUtils.toastInfo(
                    context,
                    "Unfortunately, the WhatsApp group you're looking for is not accessible at this time. It may have been deleted, its name may have been changed, or the group's permissions may have been updated."
                )
            }
        }
    }

}