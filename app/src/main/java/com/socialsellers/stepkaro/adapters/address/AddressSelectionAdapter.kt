package com.socialsellers.stepkaro.adapters.address

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.socialsellers.stepkaro.Selections
import com.socialsellers.stepkaro.databinding.CardChooseAddressBinding
import com.socialsellers.stepkaro.models.address.get.AddressGetResponse

class AddressSelectionAdapter(
    val data: AddressGetResponse
) : RecyclerView.Adapter<AddressSelectionAdapter.ViewHolder>() {

    //var selectedAddress: Int? = null
    //var selectedAddressPosition: Int? = null

    inner class ViewHolder(val binding: CardChooseAddressBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            CardChooseAddressBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bind = holder.binding
        val item = data.data!![position]

        bind.addressName.text = item.name

        val add = item
        val addressText =
            "${add.name} \n${add.phone} \n${add.houseNumber}, ${add.addressLine1}, ${add.area}, ${add.city}, ${add.state}, ${add.pincode}"
        bind.addressLineText.text = addressText

        /*val addressText =
            "${add.houseNumber}, ${add.addressLine1}, ${add.addressLine2}\n${add.area}, ${add.city}, ${add.state}\n[ ${add.pincode} ]"
        bind.addressLineText.text = addressText*/

        bind.selectIcon.isVisible = Selections.selectedAddress == item.id

        bind.root.setOnClickListener {
            Selections.selectedAddress = item.id
            //selectedAddress = item.id
           /* if (selectedAddressPosition != null){
                notifyItemChanged(selectedAddressPosition!!)
            }
            selectedAddressPosition = position*/
           // notifyItemChanged(position)

            notifyDataSetChanged()
        }

    }

    override fun getItemCount() = data.data!!.size

}