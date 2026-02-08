package com.socialsellers.stepkaro.frags

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.ShareProductsFragment2
import com.socialsellers.stepkaro.Temp
import com.socialsellers.stepkaro.adapters.product.ProductAdapter
import com.socialsellers.stepkaro.databinding.FragmentWishListBinding
import com.socialsellers.stepkaro.models.product.all.ProductListItem
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.GridSpacingItemDecoration
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.MyUtils.clearItemDecorations
import com.socialsellers.stepkaro.utils.hideKeyboard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class WishListFragment : Fragment() {

    private lateinit var bind: FragmentWishListBinding
    private lateinit var swiper: SwipeRefreshLayout
    private lateinit var rv: RecyclerView
    private lateinit var viewModel: WishListVM
    private lateinit var adapter: ProductAdapter
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        bind = FragmentWishListBinding.inflate(layoutInflater, container, false)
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
        requireContext().hideKeyboard(bind.root)

        swiper = bind.swiper

        rv = bind.wishListRv

        bind.nothingLayout.isVisible = false

        viewModel = ViewModelProvider(requireActivity())[WishListVM::class.java]

        lifecycleScope.launchWhenResumed {
            viewModel.wishListData.collect {

                if (it == null) {
                    val wishListedIDs = DataStore(requireContext()).getWishList()?.toList()

                    if (wishListedIDs.isNullOrEmpty()) {
                        bind.errorMsg.text =
                            "You haven't saved any products yet, click below to refresh."
                        bind.nothingLayout.isVisible = true
                        swiper.isVisible = false
                    } else {
                        swiper.isVisible = true
                        swiper.isRefreshing = true
                        viewModel.getWishList(wishListedIDs)
                    }

                } else {
                    if (it.isNotEmpty()) {
                        swiper.isVisible = true
                        setData(it)
                    } else {
                        swiper.isVisible = false
                        bind.errorMsg.text = "Product Did not exist on server anymore."
                        bind.nothingLayout.isVisible = true
                    }
                    swiper.isRefreshing = false
                }
            }
        }

        bind.swiper.setOnRefreshListener {
            lifecycleScope.launch {
                DataStore(requireContext()).getWishList()?.toList()
                    ?.let { viewModel.getWishList(it) }
                bind.swiper.isRefreshing = false
            }
        }

        bind.refreshBtn.setOnClickListener {
            lifecycleScope.launch {
                DataStore(requireContext()).getWishList()?.toList()
                    ?.let { viewModel.getWishList(it) }
                bind.swiper.isRefreshing = false
            }
        }
        bind.backbtn.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
        lifecycleScope.launch(Dispatchers.IO) { // Run in background thread
            val wishList = DataStore(requireContext()).getWishList()?.toList()
            withContext(Dispatchers.Main) { // Switch back to UI thread
                wishList?.let { viewModel.getWishList(it) }
            }
        }



    }

    private fun setData(data: List<ProductListItem>) {
        bind.nothingLayout.isVisible = false
        adapter = ProductAdapter(data, requireContext(), lifecycleScope = lifecycleScope)
        rv.layoutManager = MyUtils.getProductLayoutManager(requireContext())
        val itemDecoration = GridSpacingItemDecoration(Temp.storeSettings?.data?.product_list_span_mobile ?: 2, 24, false)
        rv.clearItemDecorations()
        rv.addItemDecoration(itemDecoration)
        rv.adapter = adapter

        val fragment = ShareProductsFragment2(adapter)
        requireActivity().supportFragmentManager.beginTransaction()
            .replace(R.id.shareFragment, fragment)
            .commit();
    }

//    override fun onResume() {
//        super.onResume()
//        lifecycleScope.launch {
//            DataStore(requireContext()).getWishList()?.toList()
//                ?.let { viewModel.getWishList(it) }
//        }
//    }


}

