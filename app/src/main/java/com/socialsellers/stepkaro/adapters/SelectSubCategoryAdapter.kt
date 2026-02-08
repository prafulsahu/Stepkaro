package com.socialsellers.stepkaro.adapters

import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import com.socialsellers.stepkaro.databinding.AdapterSelectSubcategoryBinding
import com.socialsellers.stepkaro.models.SubCategory
import com.socialsellers.stepkaro.utils.addImageBaseUrl

class SelectSubCategoryAdapter(val mContext: Context, val dialogAlert: AlertDialog, var mDataList: List<SubCategory>):
    RecyclerView.Adapter<SelectSubCategoryAdapter.ViewHolder>() {

    // View holder
    class ViewHolder(itemBinding: AdapterSelectSubcategoryBinding) :
        RecyclerView.ViewHolder(itemBinding.root) {
        val binding: AdapterSelectSubcategoryBinding = itemBinding
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = AdapterSelectSubcategoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        var mData= mDataList[position]
        Picasso.get().load(mData?.thumbnail?.url.addImageBaseUrl()).into(holder.binding.thumb)
        holder.binding.txtName.text=mData.name

//        holder.binding.mainLay.setOnClickListener {
//            (mContext as CategoryActivity).getNSetProductSubCategory(mData.id.toString())
//            dialogAlert.dismiss()
//        }
    }

    override fun getItemCount(): Int {
        return mDataList.size
    }
}

