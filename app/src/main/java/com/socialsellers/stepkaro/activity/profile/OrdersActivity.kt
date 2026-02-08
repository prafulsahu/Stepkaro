package com.socialsellers.stepkaro.activity.profile

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.adapters.order.OrderAdapter
import com.socialsellers.stepkaro.databinding.ActivityOrdersBinding
import com.socialsellers.stepkaro.models.order.OrderGroupUI
import com.socialsellers.stepkaro.models.order.listing.newOrderRes.OrderListingNewData
import com.socialsellers.stepkaro.utils.ConstantVariable
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.MyLoader
import com.socialsellers.stepkaro.utils.MyUtils.hide
import com.socialsellers.stepkaro.utils.isNetworkAvailable
import com.socialsellers.stepkaro.utils.showSnackbar
import com.socialsellers.stepkaro.utils.textChanges
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.util.LinkedList

@Suppress("DEPRECATION")
class OrdersActivity : AppCompatActivity() {
    private lateinit var bind: ActivityOrdersBinding
    private lateinit var viewModel: OrdersVM
    private lateinit var token: String
    private lateinit var mContext: Context
    private var loader = MyLoader()
    private lateinit var mAdapter: OrderAdapter
    private var linLayManager: LinearLayoutManager? = null
    private var mainItemList = LinkedList<OrderListingNewData>()
    private val orderGroupList = mutableListOf<OrderGroupUI>()
    private var itemList = LinkedList<OrderListingNewData>()
    private var pastVisiblesItems = 0
    private var visibleItemCount = 0
    private var totalItemCount = 0
    private var loading = true
    private var pageNo = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = ActivityOrdersBinding.inflate(layoutInflater)
        supportActionBar?.hide()
        setContentView(bind.root)
        init()
    }

    private fun init() {
        mContext = this
        viewModel = ViewModelProvider(this)[OrdersVM::class.java]
        token = DataStore(mContext).getUserToken()
        bind.backbtn.setOnClickListener { finish() }
        loader.init(mContext)
        setRecyclerView()
        setLoadMore()
        setSearchView()

        bind.orderSwiper.setOnRefreshListener {
            bind.orderSwiper.isRefreshing = false
        }

        bind.orderChipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            var tag = when {
                checkedIds.isEmpty() -> {
                    bind.orderChipGroup.check(R.id.order_all)
                    com.socialsellers.stepkaro.Constants.ORDER_TYPE.NEW
                }

                checkedIds[0] == R.id.order_all -> {
                    com.socialsellers.stepkaro.Constants.ORDER_TYPE.NEW
                }

                checkedIds[0] == R.id.order_confirm -> {
                    com.socialsellers.stepkaro.Constants.ORDER_TYPE.Confirm
                }

                checkedIds[0] == R.id.order_accepted -> {
                    com.socialsellers.stepkaro.Constants.ORDER_TYPE.Accepted
                }

                checkedIds[0] == R.id.order_declined -> {
                    com.socialsellers.stepkaro.Constants.ORDER_TYPE.Declined
                }

                checkedIds[0] == R.id.order_dispatched -> {
                    com.socialsellers.stepkaro.Constants.ORDER_TYPE.Dispatched
                }

                checkedIds[0] == R.id.order_delivered -> {
                    com.socialsellers.stepkaro.Constants.ORDER_TYPE.Delivered
                }

                checkedIds[0] == R.id.order_booked_on_transport -> {
                    com.socialsellers.stepkaro.Constants.ORDER_TYPE.Book_Transport
                }

//                checkedIds[0] == R.id.order_rto -> {
//                    com.socialsellers.template.Constants.ORDER_TYPE.Rto
//                }
//
//                checkedIds[0] == R.id.order_returned -> {
//                    com.socialsellers.template.Constants.ORDER_TYPE.Return_Accepted
//                }

                else -> {
                    null
                }
            }
            if (viewModel.tag.value == tag) return@setOnCheckedStateChangeListener
            viewModel.setTag(tag)
            pageNo = 0
            loading = true

            mainItemList.clear()
            itemList.clear()
            orderGroupList.clear()

            mAdapter.notifyDataSetChanged()
            lifecycleScope.launch {
                viewModel.getOrder(token, tag.toString(), pageNo, loader)
            }
        }

        lifecycleScope.launch {
            viewModel.tag.collectLatest {
                if (it != null) {
                    pageNo = 0
                    loading = true

                    mainItemList.clear()
                    itemList.clear()
                    orderGroupList.clear()
                    mAdapter.notifyDataSetChanged()
                    bind.searchET.setText("")
                    if (mContext.isNetworkAvailable()) {
                        loader.show(mContext.getString(R.string.wait))
                        bind.notFoundLayout.hide()
                        viewModel.getOrder(token, it.value, pageNo, loader)
                    } else {
                        showSnackbar(
                            bind.root,
                            getString(R.string.check_network)
                        )
                    }
                }
            }
        }

        lifecycleScope.launch {
            viewModel.orderList.collectLatest {
                closeLoader()
                if (it != null) {
                    Log.d("OrdersActivity", "init: $it")
                    mainItemList.clear()
                    pageNo++
                    if (!it.data.isNullOrEmpty()) {
                        if (pageNo == 0) {
                            orderGroupList.clear()
                        }
                        val sortedData = it.data.sortedByDescending { it.id }
                        mainItemList.addAll(sortedData)

                        val groupedOrders = it.data
                            .groupBy { order -> order.OrderId }
                            .map { (_, orderItems) ->

                                val firstItem = orderItems.first()

                                OrderGroupUI(
                                    orderId = firstItem.OrderId,
                                    createdAt = firstItem.createdAt,
                                    thumbnailUrl = firstItem.variant?.product?.thumbnail?.url,
                                    itemCount = orderItems.size, // 👈 number of items
                                    totalAmount = orderItems.sumOf { item -> item.price }, // 👈 sum
                                    paymentMode = firstItem.payment_mode
                                )
                            }
                            .sortedByDescending { it.orderId }


                        bind.notFoundLayout.isVisible = false
                        orderGroupList.addAll(groupedOrders)
                        mAdapter.notifyItemRangeInserted(
                            orderGroupList.size - groupedOrders.size,
                            groupedOrders.size
                        )
//                        mAdapter.notifyItemRangeInserted(0, it.data.size)
                        pageNo++
                        if (it.data.size < ConstantVariable.LIST_LIMIT_30) loading = false
                    } else loading = false
                } else loading = false
                checkSearchCondition(bind.searchET.text.toString().trim())
            }
        }

        bind.orderChipGroup.check(R.id.order_all)
    }

    private fun setRecyclerView() {
        mainItemList.clear()
        itemList.clear()
        linLayManager = LinearLayoutManager(mContext)
        linLayManager!!.orientation = LinearLayoutManager.VERTICAL
//        mAdapter = OrderAdapter(mContext, itemList)
        mAdapter = OrderAdapter(mContext, orderGroupList)
        bind.orderRv.apply {
            layoutManager = linLayManager
            adapter = mAdapter
        }
    }

    private fun setLoadMore() {
        bind.orderRv.setOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                visibleItemCount = linLayManager!!.childCount
                totalItemCount = linLayManager!!.itemCount
                pastVisiblesItems = linLayManager!!.findFirstVisibleItemPosition()
                if (loading) {
                    if (visibleItemCount + pastVisiblesItems >= totalItemCount) {
                        if (mContext.isNetworkAvailable()) {
                            loader.show(mContext.getString(R.string.wait))
                            lifecycleScope.launch {
                                viewModel.getOrder(
                                    token,
                                    viewModel.tag.value.toString(),
                                    pageNo,
                                    loader
                                )
                            }
                        } else showSnackbar(
                            bind.root,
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

    private fun checkListSize() {
        if (itemList.isNullOrEmpty()) {
            bind.orderSwiper.isVisible = false
            bind.notFoundLayout.isVisible = true
        } else {
            bind.orderSwiper.isVisible = true
            bind.notFoundLayout.isVisible = false
        }
    }

    private fun setSearchView() {
        bind.searchET.textChanges().debounce(500)
            .onEach {
                checkSearchCondition(it.toString().trim())
            }.launchIn(lifecycleScope)
    }

    private fun checkSearchCondition(searchValue: String) {
        itemList.clear()
        if (!searchValue.isNullOrEmpty()) {
            if (!mainItemList.isNullOrEmpty()) {
                mainItemList.forEach {
                    if (it.variant.product.name.trim().lowercase()
                            .contains(searchValue.lowercase())
                    )
                        itemList.add(it)
                }
            }
        } else
            itemList.addAll(mainItemList)

        mAdapter.notifyDataSetChanged()
        checkListSize()
    }

}