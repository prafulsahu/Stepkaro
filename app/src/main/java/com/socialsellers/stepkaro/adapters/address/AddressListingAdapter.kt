package com.socialsellers.stepkaro.adapters.address

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.socialsellers.stepkaro.databinding.CardAddressBinding
import com.socialsellers.stepkaro.models.address.get.AddressGetResponse
import com.socialsellers.stepkaro.models.address.get.AddressItem
import com.socialsellers.stepkaro.utils.MyUtils

class AddressListingAdapter(
    val data: AddressGetResponse,
    val context: Context,
    val deleteAction: (item: AddressItem, position: Int) -> Unit,
    val editAction: (AddressItem) -> Unit
) :
    RecyclerView.Adapter<AddressListingAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: CardAddressBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = CardAddressBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val bind = holder.binding
        val item = data.data!![position]

        bind.addressName.text = item.name

        val addressText =
            "${item.name} \n${item.phone}  \n ${item.addressLine1}, ${item.area}, ${item.city}, ${item.state}, ${item.pincode}"
        bind.addressLineText.text = addressText
        /*val addressText =
            "${item.houseNumber}, ${item.addressLine1}, ${item.addressLine2}, ${item.area}, ${item.city}, ${item.state}, ${item.pincode}"
        bind.addressLineText.text = addressText*/

        bind.deleteAddress.setOnClickListener {

            fun callDeleteAddress() {
                deleteAction(item, position)
            }

            MyUtils.showDialog(
                context,
                "Delete Address",
                "Do you want to delete this address ?",
                ::callDeleteAddress
            )
        }

        bind.editAddress.setOnClickListener {

            editAction(item)

        }


    }


    override fun getItemCount() = data.data!!.size
}