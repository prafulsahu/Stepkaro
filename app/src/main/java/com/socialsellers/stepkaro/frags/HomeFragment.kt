package com.socialsellers.stepkaro.frags

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.Temp
import com.socialsellers.stepkaro.activity.NotificationActivity
import com.socialsellers.stepkaro.activity.cart.CartActivity
import com.socialsellers.stepkaro.adapters.HomeBaseRecyclerViewAdapter
import com.socialsellers.stepkaro.databinding.FragmentHomeBinding
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.MyUtils.hide
import com.socialsellers.stepkaro.utils.MyUtils.show
import com.socialsellers.stepkaro.utils.addImageBaseUrl
import com.socialsellers.stepkaro.utils.hideKeyboard
import com.socialsellers.stepkaro.utils.isNetworkAvailable
import com.socialsellers.stepkaro.utils.showSnackbar
import com.squareup.picasso.Picasso
import kotlinx.coroutines.launch


class HomeFragment : Fragment() {


    //    private var swipeTask: SwipeTask? = null
    //    private var swipeTimer: Timer? = null

    lateinit var bind: FragmentHomeBinding
    val viewModel: HomeVM by viewModels()
    override fun onResume() {
        super.onResume()
        checkCartCount()
    }

    /*  inner class SwipeTask : TimerTask() {
          override fun run() {
              bind.mobileBannerRV.post {
                  if (bannerAdapter.itemCount > 2) {
                      val nextPage: Int = ((scrollManager?.findFirstVisibleItemPosition() ?: 0) + 1) %
                              bannerAdapter.itemCount
                      bind.mobileBannerRV.smoothScrollToPosition(nextPage)
                  }
              }
          }
      }*/

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        bind = FragmentHomeBinding.inflate(layoutInflater, container, false)

        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        requireContext().hideKeyboard(bind.root)
        bind.loadingLayout.hide()
        val url = Temp.brandInfo?.data?.homescreen_logo?.url
        if (url.isNullOrEmpty()) bind.brandName.apply {
            text = Temp.brandInfo?.data?.name ?: ""
            show()
//                bind.brandLogo.hide()
        }
        else bind.brandLogo.apply {
            show()
            bind.brandName.hide()
            imageTintList = null
            Picasso.get().load(url.addImageBaseUrl()).into(this)
        }
        checkIfAllLoaded()



        lifecycleScope.launch {
//            if (viewModel.bannerData.value.isNullOrEmpty()) {
//                viewModel.getBannerData()
//            }
            if (viewModel.categoryList.value != null) {
                viewModel.getCategory()
            }
            if (viewModel.allCollection.value.isNullOrEmpty()) {
                viewModel.getCollection()
            }
            if (viewModel.productData.value.isNullOrEmpty()) {
                if (Temp.token != "") {
                    viewModel.getProducts(token = DataStore(requireContext()).getUserToken())
                }
            }
//            viewModel.getProducts(DataStore(requireContext()).getUserToken())
//            viewModel.getBannerData()
//            viewModel.getCategory()
//            viewModel.getCollection()
            checkIfAllLoaded()
        }
        bind.homeRecyclerView.apply {
            adapter = HomeBaseRecyclerViewAdapter(
                viewModel, requireActivity(), lifecycleScope, ::checkIfAllLoaded
            )
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false)
        }

        lifecycleScope.launch {
            viewModel.groupsList.collect {
                if (it.isNullOrEmpty()) {
                    bind.whatsAppBtn.isVisible = false
//                    viewModel.getGroups()
                    checkIfAllLoaded()
                } else {
                    bind.whatsAppBtn.isVisible = true
                }
            }
        }

        bind.notifs.setOnClickListener {
            startActivity(Intent(requireContext(), NotificationActivity::class.java))
        }

        if (Temp.storeSettings?.data?.store_type.equals(
                com.socialsellers.stepkaro.Constants.StoreMode.B2B.value,
                true
            ) || Temp.storeSettings?.data?.store_type.equals(
                com.socialsellers.stepkaro.Constants.StoreMode.WHATSAPP.value,
                true
            )
        ) bind.layRelCart.isVisible = false

        bind.cart.setOnClickListener {
            if (requireContext().isNetworkAvailable()) startActivity(
                Intent(
                    requireContext(),
                    CartActivity::class.java
                )
            )
            else requireContext().showSnackbar(it, getString(R.string.check_network))
        }

        bind.txtCartCount.setOnClickListener {
            if (requireContext().isNetworkAvailable()) startActivity(
                Intent(
                    requireContext(),
                    CartActivity::class.java
                )
            )
            else requireContext().showSnackbar(it, getString(R.string.check_network))
        }

        bind.whatsAppBtn.setOnClickListener {
            if (viewModel.groupsList.value.isNullOrEmpty()) {
                MyUtils.toastWarning(requireContext(), "No Groups Added By Admin")
            } else {
//                ModalWhatsAppGroups(requireContext(), viewModel.groupsList.value!!).show()
            }
        }


        bind.searchLayout.setOnClickListener {
//            findNavController().navigate(R.id.action_homeFragment_to_searchFragment)
            findNavController().navigate(R.id.action_homeNewFragment_to_categoryAllFragment)
        }

    }


    private fun checkCartCount() {
        val cartItem = DataStore(requireContext()).getCartListNew()
        bind.txtCartCount.isVisible = true
        if (!cartItem?.data.isNullOrEmpty()) bind.txtCartCount.text =
            cartItem?.data?.size.toString()
        else bind.txtCartCount.isVisible = false
    }


    private fun checkIfAllLoaded() {
        bind.loadingLayout.isVisible =
            !(viewModel.isBannerLoaded.value || viewModel.isCategoryLoaded.value || viewModel.isProductLoaded.value || viewModel.isStaticCollectionLoaded.value)
        Log.d(
            "okhttp HomeFragment",
            "checkIfAllLoaded: bannerLoaded = ${viewModel.isBannerLoaded.value}"
        )
        Log.d(
            "okhttp HomeFragment",
            "checkIfAllLoaded: categoryLoaded = ${viewModel.isCategoryLoaded.value}"
        )
        Log.d(
            "okhttp HomeFragment",
            "checkIfAllLoaded: productLoaded = ${viewModel.isProductLoaded.value}"
        )
        Log.d(
            "okhttp HomeFragment",
            "checkIfAllLoaded: staticCollectionLoaded = ${viewModel.isStaticCollectionLoaded.value}"
        )
    }

}





