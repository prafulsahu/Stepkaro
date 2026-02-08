package com.socialsellers.stepkaro.activity.profile

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Window
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.adapters.MyEnquiresAdapter
import com.socialsellers.stepkaro.databinding.ActivityMyEnquiresListBinding
import com.socialsellers.stepkaro.models.DataMyEnquires
import com.socialsellers.stepkaro.utils.ConstantVariable
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.MyLoader
import com.socialsellers.stepkaro.utils.MyUtils.hide
import com.socialsellers.stepkaro.utils.MyUtils.show
import com.socialsellers.stepkaro.utils.isNetworkAvailable
import com.socialsellers.stepkaro.utils.showSnackbar
import kotlinx.coroutines.launch
import java.util.LinkedList

class MyEnquiresActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMyEnquiresListBinding
    private lateinit var viewModel: OrdersVM
    private lateinit var token: String
    private lateinit var mContext: Context
    private var loader = MyLoader()
    private lateinit var mAdapter: MyEnquiresAdapter
    private var mainItemList = LinkedList<DataMyEnquires>()
    private var linLayManager: LinearLayoutManager? = null
    private var pastVisiblesItems = 0
    private var visibleItemCount = 0
    private var totalItemCount = 0
    private var loading = true
    private var pageNo = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE)
        supportActionBar?.hide()
        binding = ActivityMyEnquiresListBinding.inflate(LayoutInflater.from(this))
        setContentView(binding.root)
        init()
    }

    private fun init() {
        mContext = this
        viewModel = ViewModelProvider(this)[OrdersVM::class.java]
        token = DataStore(mContext).getUserToken()
        binding.backBtn.setOnClickListener { finish() }
        loader.init(mContext)
        setRecyclerView()
        setLoadMore()

        lifecycleScope.launch {
            viewModel.myEnquiresListData.collect {
                closeLoader()
                if (it != null) {
                    if (binding.notFoundLayout.isVisible)
                        binding.notFoundLayout.hide();
                    if (!binding.rvList.isVisible)
                        binding.rvList.show()
                    pageNo++
                    if (it.data.isNullOrEmpty()) {
                        loading = false
                        if (mainItemList.isNullOrEmpty()) {
                            binding.notFoundLayout.show()
                            binding.rvList.hide()
                        }
                    } else {
                        mainItemList.addAll(it.data)
                        mAdapter.notifyDataSetChanged()
                        if (it.data.size < ConstantVariable.LIST_LIMIT_30) loading = false
                    }
                } else loading = false
            }
        }

        lifecycleScope.launch {
            loader.show(mContext.getString(R.string.wait))
            viewModel.myEnquiresListData(loader, token, pageNo)
        }

    }

    private fun setRecyclerView() {
        mainItemList.clear()
        linLayManager = LinearLayoutManager(mContext)
        linLayManager!!.orientation = LinearLayoutManager.VERTICAL
        mAdapter = MyEnquiresAdapter(mContext, mainItemList)
        binding.rvList.apply {
            layoutManager = linLayManager
            adapter = mAdapter
        }
    }

    private fun setLoadMore() {
        binding.rvList.setOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                visibleItemCount = linLayManager!!.childCount
                totalItemCount = linLayManager!!.itemCount
                pastVisiblesItems = linLayManager!!.findFirstVisibleItemPosition()
                if (loading) {
                    if (visibleItemCount + pastVisiblesItems >= totalItemCount) {
                        if (mContext.isNetworkAvailable()) {
                            loader.show(mContext.getString(R.string.wait))
                            lifecycleScope.launch {
                                viewModel.myEnquiresListData(loader, token, pageNo)
                            }
                        } else showSnackbar(
                            binding.root,
                            getString(R.string.check_network)
                        )
                    }
                }
            }
        })
    }

    private fun closeLoader() {
        loading = true
        mAdapter.notifyDataSetChanged()
        loader.dismiss()
    }
}