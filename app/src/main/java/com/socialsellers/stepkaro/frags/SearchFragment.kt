package com.socialsellers.stepkaro.frags

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.Temp
import com.socialsellers.stepkaro.activity.ProductInfoActivity
import com.socialsellers.stepkaro.adapters.SearchAdapter
import com.socialsellers.stepkaro.adapters.SearchHistoryAdapter
import com.socialsellers.stepkaro.adapters.home.HomeProductAdapter
import com.socialsellers.stepkaro.databinding.FragmentSearchBinding
import com.socialsellers.stepkaro.dialog.ModalFilterBy
import com.socialsellers.stepkaro.dialog.ModalSortBy
import com.socialsellers.stepkaro.models.product.all.ProductListItem
import com.socialsellers.stepkaro.utils.ConstantVariable
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.GridSpacingItemDecoration
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.MyUtils.clearItemDecorations
import com.socialsellers.stepkaro.utils.MyUtils.hide
import com.socialsellers.stepkaro.utils.hideKeyboard
import com.socialsellers.stepkaro.utils.isNetworkAvailable
import com.socialsellers.stepkaro.utils.showSnackbar
import com.socialsellers.stepkaro.utils.toastError
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.LinkedList

class SearchFragment : Fragment() {
    private lateinit var bind: FragmentSearchBinding
    lateinit var viewModel: SearchVM
    private lateinit var token: String
    private lateinit var mContext: Context
    private lateinit var mAdapter: SearchAdapter
    private var mainItemList = LinkedList<ProductListItem>()
    private var pastVisiblesItems = 0
    private var visibleItemCount = 0
    private var totalItemCount = 0
    private var loading = true
    private var pageNo = 0
    private lateinit var productAdapter: HomeProductAdapter
    private var productLoaded: Boolean = false
    private var productData: MutableList<ProductListItem> = mutableListOf()

    fun View.showKeyboard() {
        this.post {
            this.requestFocus()
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(this, InputMethodManager.SHOW_IMPLICIT)
        }
    }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        bind = FragmentSearchBinding.inflate(layoutInflater, container, false)
        requireActivity().findViewById<View>(R.id.bottomNav)?.visibility = View.GONE
        return bind.root
    }
    override fun onDestroyView() {
        super.onDestroyView()

        // Show bottom navigation again when exiting SearchFragment
        requireActivity().findViewById<View>(R.id.bottomNav)?.visibility = View.VISIBLE
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bind.swiperSearch.isRefreshing = false
        mContext = requireContext()
//        mContext.showKeyboard(bind.searchET)
        viewModel = ViewModelProvider(requireActivity())[SearchVM::class.java]
        token = DataStore(mContext).getUserToken()
        setRecyclerView()
        bind.swiperSearch.setOnRefreshListener {
            bind.swiperSearch.isRefreshing = false
        }
        bind.searchET.requestFocus()
        bind.searchET.showKeyboard()


        bind.sortByBtn.setOnClickListener {
            ModalSortBy(mContext, requireActivity(), viewModel, ::hitSearch).show()
        }

        bind.filterByBtn.setOnClickListener {
            lifecycleScope.launch {
                ModalFilterBy(mContext, requireActivity(), viewModel, ::hitSearch).show()
            }
        }
        bind.backbtn.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        lifecycleScope.launchWhenStarted {
            viewModel.productData.collect {
                bind.swiperSearch.isRefreshing = false
                loading = true
                if (it != null) {
                    if (!it.data.isNullOrEmpty()) {
                        pageNo++
                        mainItemList.addAll(it.data)
                        setData()
                        if (it.data.size < ConstantVariable.LIST_LIMIT_30) loading = false
//                        bind.swiperSearch.show()
                    } else
                        noData()
                } else
                    noData()
            }
        }


        bind.searchET.afterTextChangedDelayed {
            if (mContext.isNetworkAvailable()) {
                if (!it.trim().isNullOrEmpty())
                    DataStore(mContext).setSearchHistory(it.trim())
                lifecycleScope.launch {
                    pageNo = 0
                    mainItemList.clear()
                    mAdapter.notifyDataSetChanged()
                    searchProducts()
                }
            } else mContext.showSnackbar(
                bind.root,
                getString(R.string.check_network)
            )
        }
        bindData()
    }
    private fun bindData() {

        lifecycleScope.launch {
            viewModel.productData.collectLatest {
                loading = true
                if (it != null) {
                    if (it.data.isNullOrEmpty()) {
                        bind.homeProductRecyclerView.hide()
                    }
                }
                if (it != null) {
                    if (!it.data.isNullOrEmpty()) {
                        pageNo++
                        if (it.data.size < ConstantVariable.LIST_LIMIT_30) loading = false
                        productData = mutableListOf()
                        productData.addAll(it.data)
                        productAdapter = HomeProductAdapter(
                            this@SearchFragment.requireActivity(),
                            productData,
                            ::onCLickProduct,
                            ::onLongCLickProduct
                        )
                        val spanCount = Temp.storeSettings?.data?.product_list_span_mobile ?: 2
                        val layoutManager = GridLayoutManager(requireContext(), spanCount)
                        bind.homeProductRecyclerView.layoutManager = layoutManager
                        bind.homeProductRecyclerView.adapter = productAdapter
                        val itemDecoration = GridSpacingItemDecoration(spanCount, 24, false)
                        bind.homeProductRecyclerView.clearItemDecorations()
                        bind.homeProductRecyclerView.addItemDecoration(itemDecoration)
                        productAdapter.notifyDataSetChanged()
                        productLoaded = true
                        setLoadMore(layoutManager)
                        bind.searchResultRv.isVisible = false
                        bind.homeProductRecyclerView.isVisible = true
                    }
                }
            }
        }
    }
    private fun onCLickProduct(product: ProductListItem, cardView: CardView) {
        if (viewModel.selectedProductData.value.isEmpty()) {
            if (requireContext().isNetworkAvailable()) {
                val intent = Intent(requireContext(), ProductInfoActivity::class.java)
                intent.putExtra("pid", "${product.id}")
                requireContext().startActivity(intent)
            } else requireContext().toastError(requireContext().getString(R.string.check_network))
        } else {
            viewModel.selectDeselectProduct(product)
        }
        lifecycleScope.launch {
            viewModel.selectedProductData.collectLatest {
                if (!it.isEmpty()) {
                    cardView.isVisible = !cardView.isVisible
                }
                if (it.isEmpty()) {

                    cardView.isVisible = false
                } else {

                }
            }
        }
    }

    private fun onLongCLickProduct(product: ProductListItem, cardView: CardView) {
        cardView.isVisible = !cardView.isVisible

        // ✅ Log the clicked product
        Log.d("ProductSelection", "Long clicked Product: ID=${product.id}, Name=${product.name}")

        viewModel.selectDeselectProduct(product) // Add or remove from selection

        lifecycleScope.launch {
            viewModel.selectedProductData.collectLatest { selectedProducts ->
                // ✅ Log the updated selected product list
                Log.d("ProductSelection", "Total selected products: ${selectedProducts.size}")

                if (selectedProducts.isEmpty()) {

                } else {
//                    bind.selectedItemsCount.text = selectedProducts.size.toString()
//                    bind.shareCard.show()
                }

                // ✅ Log each selected product
                selectedProducts.forEach { selectedProduct ->
                    Log.d("ProductSelection", "Selected: ID=${selectedProduct.id}, Name=${selectedProduct.name}, Variant=${selectedProduct.variants}")
                }
            }
        }
    }

    private fun setRecyclerView() {
        mainItemList.clear()
        bind.searchResultRv.apply {
            MyUtils.getProductLayoutManager(mContext).let { layManagerTemp ->
                layManagerTemp.orientation = LinearLayoutManager.VERTICAL
                val spacingInPixels = resources.getDimensionPixelSize(R.dimen.home_product_spacing)
                addItemDecoration(
                    GridSpacingItemDecoration(layManagerTemp.spanCount, spacingInPixels, true)
                )
                bind.searchResultRv.layoutManager = layManagerTemp
                setLoadMore(layManagerTemp)
            }
            mAdapter = SearchAdapter(mainItemList, mContext)
            adapter = mAdapter
        }
    }

    private fun setLoadMore(layManagerTemp: GridLayoutManager) {
        bind.searchResultRv.setOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                visibleItemCount = layManagerTemp.childCount ?: 0
                totalItemCount = layManagerTemp.itemCount ?: 0
                pastVisiblesItems = layManagerTemp.findFirstVisibleItemPosition()
                if (loading) {
                    if (visibleItemCount + pastVisiblesItems >= totalItemCount) {
                        if (mContext.isNetworkAvailable()) {
                            lifecycleScope.launch {
                                searchProducts()
                            }
                        } else mContext.showSnackbar(
                            bind.root,
                            getString(R.string.check_network)
                        )
                    }
                }
            }
        })
    }

    private fun TextView.afterTextChangedDelayed(afterTextChanged: (String) -> Unit) {
        this.addTextChangedListener(object : TextWatcher {
            var timer: CountDownTimer? = null

            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}

            override fun afterTextChanged(editable: Editable?) {
                timer?.cancel()
                timer = object : CountDownTimer(700, 700) {
                    override fun onTick(millisUntilFinished: Long) {}
                    override fun onFinish() {
                        afterTextChanged.invoke(editable.toString())
                    }
                }.start()
            }
        })
    }

    private fun hitSearch() {
        if (mContext.isNetworkAvailable()) {
            lifecycleScope.launch {
                pageNo = 0
                mainItemList.clear()
                mAdapter.notifyDataSetChanged()
                searchProducts()
            }
        } else mContext.showSnackbar(
            bind.root,
            getString(R.string.check_network)
        )
    }

    private fun searchFromHistory(searchData: String) {
        bind.searchET.setText(searchData)
        bind.searchET.setSelection(searchData.length)
        mContext.hideKeyboard(bind.root)
    }

    private fun noData() {
        loading = false
        if (mainItemList.isNullOrEmpty()) {
            if (bind.searchET.text.toString().trim().isNullOrEmpty())
                showSearchHistoryData()
            else
                showEmpty()
        }
    }

    private fun showSearchHistoryData() {
        val history = DataStore(mContext).getSearchHistory()
        if (!history.isNullOrEmpty()) {
            bind.notFoundLayout.isVisible = false
            bind.swiperSearch.isVisible = false
            bind.searchHistoryRv.isVisible = false
            bind.searchHistoryRv.adapter =
                SearchHistoryAdapter(
                    history.toMutableList(),
                    mContext,
                    ::showSearchHistoryData,
                    ::searchFromHistory
                )
        } else
            showEmpty()
    }

    private suspend fun searchProducts() {
        bind.swiperSearch.isVisible = true
        bind.swiperSearch.isRefreshing = true
        var searchText = bind.searchET.text.toString().trim()
//        if(searchText.isEmpty()){
//            searchText = " "
//        }
        viewModel.getProductListing(searchText, pageNo, bind.swiperSearch)
    }

    private fun setData() {
        mAdapter.notifyDataSetChanged()
        bind.searchHistoryRv.isVisible = false
        bind.notFoundLayout.isVisible = false
        bind.swiperSearch.isVisible = true
        bind.searchResultRv.isVisible = true
        bind.homeProductRecyclerView.isVisible = false // <-- explicitly show both
    }


    private fun showEmpty() {
        bind.searchHistoryRv.isVisible = false
        bind.notFoundLayout.isVisible = true
        bind.swiperSearch.isVisible = false
    }

    override fun onResume() {
        super.onResume()
        bind.searchET.setText("")
    }
}
