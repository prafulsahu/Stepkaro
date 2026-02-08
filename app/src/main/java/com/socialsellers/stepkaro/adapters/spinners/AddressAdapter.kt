package com.socialsellers.stepkaro.adapters.spinners

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.models.address.get.AddressGetResponse

class AddressAdapter(val data:AddressGetResponse,val context: Context) : BaseAdapter() {

    override fun getCount() = data.data!!.size

    override fun getItem(i: Int): Any {
        return i
    }

    override fun getItemId(i: Int): Long {
        return i.toLong()
    }

    @SuppressLint("MissingInflatedId")
    override fun getView(i: Int, view: View?, viewGroup: ViewGroup?): View {
        val cardView = LayoutInflater.from(context).inflate(R.layout.card_spinner_address,viewGroup,false)

        val name = cardView.findViewById<TextView>(R.id.addressName)
        val addLine1 = cardView.findViewById<TextView>(R.id.addressLine2)
        val addLine2 = cardView.findViewById<TextView>(R.id.addressLine1)
        val pincode = cardView.findViewById<TextView>(R.id.pincode)
        val area = cardView.findViewById<TextView>(R.id.area)
        val city = cardView.findViewById<TextView>(R.id.city)
        val state = cardView.findViewById<TextView>(R.id.state)

        val item = data.data!![i]

        name.text = item.name
        addLine1.text=item.addressLine1
        addLine2.text=item.addressLine2
        pincode.text=item.pincode
        area.text=item.area
        city.text=item.city
        state.text=item.state

        return cardView
    }
}