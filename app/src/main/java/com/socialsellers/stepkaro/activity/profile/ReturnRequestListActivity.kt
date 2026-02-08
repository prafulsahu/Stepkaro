package com.socialsellers.stepkaro.activity.profile

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Window
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.adapters.ReturnRequestAdapter
import com.socialsellers.stepkaro.databinding.ActivityReturnRequestListBinding
import com.socialsellers.stepkaro.models.ReturnRequestListModal
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.MyLoader
import kotlinx.coroutines.launch
import java.util.LinkedList

class ReturnRequestListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityReturnRequestListBinding
    private lateinit var viewModel: OrdersVM
    private lateinit var token: String
    private lateinit var mContext: Context
    private var loader = MyLoader()
    private lateinit var mAdapter: ReturnRequestAdapter
    private var mainItemList = LinkedList<ReturnRequestListModal>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = ActivityReturnRequestListBinding.inflate(LayoutInflater.from(this))
        init()
    }

    private fun init() {
        mContext = this
        viewModel = ViewModelProvider(this)[OrdersVM::class.java]
        token = DataStore(mContext).getUserToken()
        binding.backBtn.setOnClickListener { finish() }
        loader.init(mContext)
        setRecyclerView()

        lifecycleScope.launch {
            viewModel.returnRequestListData.collect {
                loader.dismiss()
                if (it != null) {
                    mainItemList.addAll(it)
                    mAdapter.notifyDataSetChanged()
                    if (it.isEmpty()) {
                        binding.notFoundLayout.isVisible = true
                    }
                }
            }
        }

        lifecycleScope.launch {
            loader.show(mContext.getString(R.string.wait))
            viewModel.returnRequestListData(mContext, loader, token, binding.notFoundLayout)
        }

    }

    private fun setRecyclerView() {
        mainItemList.clear()
        mAdapter = ReturnRequestAdapter(mContext, mainItemList)
        binding.rvList.adapter = mAdapter
    }
}