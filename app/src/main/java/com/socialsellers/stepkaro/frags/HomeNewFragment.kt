package com.socialsellers.stepkaro.frags

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.DisplayMetrics
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.slider.LabelFormatter
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.Selections
import com.socialsellers.stepkaro.Temp
import com.socialsellers.stepkaro.activity.NotificationActivity
import com.socialsellers.stepkaro.activity.ProductInfoActivity
import com.socialsellers.stepkaro.activity.globals.CategoryAllActivity
import com.socialsellers.stepkaro.activity.globals.CollectionActivity
import com.socialsellers.stepkaro.adapters.HomeCollectionAdapter
import com.socialsellers.stepkaro.adapters.MarqueeAdapter
import com.socialsellers.stepkaro.adapters.category.CategoryHomeAdapter
import com.socialsellers.stepkaro.adapters.filter.CategoryFilterAdapter
import com.socialsellers.stepkaro.adapters.home.HomeProductAdapter
import com.socialsellers.stepkaro.adapters.home.HomeProductAdapter2
import com.socialsellers.stepkaro.adapters.spinners.BannerAdapter
import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.databinding.DrawerFilterBinding
import com.socialsellers.stepkaro.databinding.DrawerSortBinding
import com.socialsellers.stepkaro.databinding.FragmentHomeNewBinding
import com.socialsellers.stepkaro.models.banner.BannerAttributes
import com.socialsellers.stepkaro.models.banner.toCustomBean
import com.socialsellers.stepkaro.models.product.all.ProductListItem
import com.socialsellers.stepkaro.utils.ConstantVariable
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.GridSpacingItemDecoration
import com.socialsellers.stepkaro.utils.GridSpacingItemDecoration2
import com.socialsellers.stepkaro.utils.HorizontalSpaceItemDecoration
import com.socialsellers.stepkaro.utils.MyLoader
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.MyUtils.clearItemDecorations
import com.socialsellers.stepkaro.utils.MyUtils.hide
import com.socialsellers.stepkaro.utils.MyUtils.setNewChecked
import com.socialsellers.stepkaro.utils.MyUtils.show
import com.socialsellers.stepkaro.utils.MyUtils.toastInfo
import com.socialsellers.stepkaro.utils.downloadFile
import com.socialsellers.stepkaro.utils.getScreenHeightBasedOnRatio
import com.socialsellers.stepkaro.utils.isAppInstalled
import com.socialsellers.stepkaro.utils.isNetworkAvailable
import com.socialsellers.stepkaro.utils.openWhatsAppChat
import com.socialsellers.stepkaro.utils.saveBitmapImage
import com.socialsellers.stepkaro.utils.shareData
import com.socialsellers.stepkaro.utils.showSnackbar
import com.socialsellers.stepkaro.utils.toastError
import com.socialsellers.stepkaro.utils.toastInfo
import com.zhpan.bannerview.BaseBannerAdapter
import com.zhpan.bannerview.BaseViewHolder
import com.zhpan.bannerview.constants.PageStyle
import com.zhpan.indicator.enums.IndicatorSlideMode
import com.zhpan.indicator.enums.IndicatorStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.net.URL
import java.util.Date


const val linkType = "LINK"
const val productType = "PRODUCT"
const val collectionType = "COLLECTION"

@Suppress("DEPRECATION")
class HomeNewFragment : Fragment() {

    private var _binding: FragmentHomeNewBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeVM by viewModels()

    private lateinit var productAdapter: HomeProductAdapter
    private lateinit var productAdapter2: HomeProductAdapter2
    private lateinit var bannerAdapter: BannerAdapter

//    private var sellingProductData: MutableList<ProductListItem> = mutableListOf()

    private var productData: MutableList<ProductListItem> = mutableListOf()

    private var productLoaded: Boolean = false

    private lateinit var token: String
    private lateinit var packageType: String

    private var pastVisiblesItems = 0
    private var visibleItemCount = 0
    private var totalItemCount = 0
    private var scrollPosition = 0
    private var loading = true
    private var pageNo = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("HomeNewFragment", "onCreate called")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        Log.d("HomeNewFragment", "onDestroyView called")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeNewBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        token = DataStore(requireContext()).getUserToken()

        viewModel.fetchBrandAndCategory()

        // Observe loading state
        lifecycleScope.launchWhenStarted {
            viewModel.isLoading.collect { isLoading ->
                if (!isLoading) {
                    binding.loadingLayout.hide()
                    binding.contentLayout.show()
                }
            }
        }

        // Observe brand logo visibility and URL
        lifecycleScope.launchWhenStarted {
            viewModel.isBrandLogoVisible.collect { isVisible ->
                binding.brandLogo.isVisible = isVisible
            }
        }

        lifecycleScope.launchWhenStarted {
            viewModel.brandLogoUrl.collect { logoUrl ->
                if (!logoUrl.isNullOrEmpty()) {
                    Glide.with(requireContext()).load(logoUrl).into(binding.brandLogo)
                }
            }
        }

        binding.shareCard.hide() // What is the use of it ?? Need to check it.



        binding.notifs.setOnClickListener {
            startActivity(Intent(requireContext(), NotificationActivity::class.java))
        }

        binding.cart.setOnClickListener {
            findNavController().navigate(
                R.id.wishListFragment2,
                null,
                NavOptions.Builder().setPopUpTo(R.id.homeNewFragment, false).build()
            )
        }

        bindData()

        binding.textAll.setOnClickListener {
            startActivity(Intent(requireContext(), CategoryAllActivity::class.java))
        }

        binding.sortLayout.setOnClickListener { showSortDrawer() }
        binding.filterLayout.setOnClickListener { showFilterDrawer() }

        binding.swiper.setOnRefreshListener {
            lifecycleScope.launch {
                viewModel.getProducts(token)
                binding.swiper.isRefreshing = false
            }
        }

        binding.shareBtn.setOnClickListener {
            requireContext().shareData(
                MyUtils.makeShareText(viewModel.selectedProductData.value), "Share Products", ""
            )

        }

        binding.wpBtn.setOnClickListener {
            checkConditions("com.whatsapp")
        }

        binding.wpBusinessBtn.setOnClickListener {
            checkConditions("com.whatsapp.w4b")
        }

        binding.btnDownload.setOnClickListener {
            var url = "${ApiInstance.DOMAIN}/api/catalogue/"
            viewModel.selectedProductData.value.forEach {
                url += "${it.id}_"
            }
            url += "/${Temp.userInfoGlobal?.phone ?: ""}"
            val fileName = "Allied_Catalogue_${Date().time}.pdf"
            requireContext().downloadFile(url, fileName)
        }

        binding.whatsAppBtn.setOnClickListener {
            showWhatsAppOptionsDialog()
        }


        binding.close.setOnClickListener {
            binding.shareCard.hide()
            lifecycleScope.launch {
                viewModel.removeAllSelectedProducts()
                productAdapter.notifyDataSetChanged()
            }
        }

        binding.sharePDFBtn.setOnClickListener {
            /*if(mContext.isNetworkAvailable()) {
                sharePDF()
                adapter._isSelectionMode.value = false
            }else
                mContext.showToast(mContext.getString(R.string.check_network))*/
        }

        binding.searchBadge.setOnClickListener {
            findNavController().navigate(
                R.id.searchFragment,
                null,
                NavOptions.Builder().setPopUpTo(R.id.homeNewFragment, false).build()
            )
        }
        binding.searchET.setOnClickListener {
            findNavController().navigate(
                R.id.searchFragment,
                null,
                NavOptions.Builder().setPopUpTo(R.id.homeNewFragment, false).build()
            )
        }
        binding.searchL.setOnClickListener {
            findNavController().navigate(
                R.id.searchFragment,
                null,
                NavOptions.Builder().setPopUpTo(R.id.homeNewFragment, false).build()
            )
        }


    }

    @SuppressLint("MissingInflatedId")
    private fun showWhatsAppOptionsDialog() {
        val dialogView =
            LayoutInflater.from(requireContext()).inflate(R.layout.dialog_whatsapp_option, null)
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .setCancelable(true)
            .create()

        dialog.show()

        val joinGroupBtn = dialogView.findViewById<TextView>(R.id.joinGroupBtn)
        val chatWithSellerBtn = dialogView.findViewById<TextView>(R.id.chatWithSellerBtn)
//        val cancelBtn = dialogView.findViewById<ImageView>(R.id.cancelBtn) // ✅ FIXED

        val number = Temp.brandInfo?.data?.whatsapp_number

        // Join Group Button
        joinGroupBtn.setOnClickListener {
            dialog.dismiss()
            joinWhatsAppGroupWithAPI()
        }

        // Chat with Seller Button
        chatWithSellerBtn.setOnClickListener {
            dialog.dismiss()
            if (!number.isNullOrEmpty()) {
                requireContext().openWhatsAppChat(number)
            } else {
                Toast.makeText(
                    requireContext(),
                    "WhatsApp number not available",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // Cancel Button
//        cancelBtn.setOnClickListener {
//            dialog.dismiss()
//        }
    }


    private fun joinWhatsAppGroupWithAPI() {
        lifecycleScope.launch {
            try {
                viewModel.getGroups2()
                val groups = viewModel.groupsList.value

                if (!groups.isNullOrEmpty()) {
                    val groupLink = groups.first().url // Get the first group's URL

                    if (!groupLink.isNullOrEmpty()) {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(groupLink))
                        requireContext().startActivity(intent)
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "WhatsApp group link not available",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    Toast.makeText(requireContext(), "No WhatsApp groups found", Toast.LENGTH_SHORT)
                        .show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun shareTextOnWhatsApp(text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            `package` = "com.whatsapp"
        }

        if (intent.resolveActivity(requireContext().packageManager) != null) {
            startActivity(intent)
        } else {
            toastInfo(requireContext(), "Whatsapp not installed")
        }
    }

    fun shareData(msg: String, subject: String, packageName: String) {
        if (requireContext().isNetworkAvailable()) {
            val intent = Intent(Intent.ACTION_SEND)
            intent.type = "text/*"
            intent.putExtra(Intent.EXTRA_TEXT, msg)
            if (subject.isNotEmpty()) intent.putExtra(Intent.EXTRA_SUBJECT, subject)
            else intent.setPackage(packageName)
            if (intent.resolveActivity(
                    requireContext().packageManager
                ) == null
            ) {
                requireContext().toastError((this.getString(R.string.please_install_whatsapp)))
                return
            }
            //startActivity(intent)
            startActivity(Intent.createChooser(intent, "Share Via"))
        } else requireContext().toastError(this.getString(R.string.check_network))
    }


    private fun makeInfoText(): String {
        var msg = "\n"
        for (productItem in viewModel.selectedProductData.value) {
            val line1 = "_*Name:*_ ${productItem.name}\n\n"
            val line2 = "_*Variants:*_\n"
            var variantsLine = ""
            productItem.variants?.forEach {
                variantsLine += "    ${it.name} ➡️ ₹ ${it.price}\n"
            }
//            val line3 = "\n_*Description:*_ ${productItem.desc}\n"
            val line3 = "\n-----------------\n"
            val line4 = "\n"
            val newMsg = line1 + line2 + variantsLine + line3 + line4
            msg += newMsg

        }
        return msg
    }

    private fun setMarquee() {
        lifecycleScope.launch {
            viewModel.marqueeData.collectLatest {
                Log.d("MarqueeTAG", "setMarquee: $it")
                if (!it.isNullOrEmpty()) {
                    binding.marquee.adapter = MarqueeAdapter(requireContext(), data = it)
                    binding.marquee.setLoopEnabled(true)
                    binding.marquee.setCanTouch(false)
                    binding.marquee.openAutoScroll(speed = 40, reverse = false)
                    binding.marquee.show()
                } else {
                    binding.marquee.hide()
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
                    binding.shareCard.hide()
                    cardView.isVisible = false
                } else {
                    binding.shareCard.show()
                }
                binding.selectedItemsCount.text = it.size.toString()
            }
        }
    }

    private fun onLongCLickProduct(product: ProductListItem, cardView: CardView) {
        cardView.isVisible = !cardView.isVisible
        viewModel.selectDeselectProduct(product)
        lifecycleScope.launch {
            viewModel.selectedProductData.collectLatest {
                if (it.isEmpty()) {
                    binding.shareCard.hide()
                } else {
                    binding.selectedItemsCount.text = it.size.toString()
                    binding.shareCard.show()
                }
            }
        }
    }

    private fun setLoadMore(layManagerTemp: GridLayoutManager) {
        binding.homeProductRecyclerView.setOnScrollListener(object :
            RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                visibleItemCount = layManagerTemp.childCount ?: 0
                totalItemCount = layManagerTemp.itemCount ?: 0
                pastVisiblesItems = layManagerTemp.findFirstVisibleItemPosition()
                if (loading) {
                    if (visibleItemCount + pastVisiblesItems >= totalItemCount) {
                        if (requireContext().isNetworkAvailable()) {
                            lifecycleScope.launch {
                                delay(800)
                                viewModel.getProducts(token, pageNo)
                            }
                        } else requireContext().showSnackbar(
                            binding.root, getString(R.string.check_network)
                        )
                    }
                }
            }
        })
    }


    private fun bindData() {
        binding.loadingProductLayout.show()
        lifecycleScope.launch {
            viewModel.productData.collectLatest {
                loading = true
                if (it.isNullOrEmpty()) {
                    binding.loadingProductLayout.hide()
                    binding.homeProductRecyclerView.hide()
                    binding.txtNoProduct.show()
                }
                if (!it.isNullOrEmpty()) {
                    pageNo++
                    if (it.size < ConstantVariable.LIST_LIMIT_30) loading = false
                    productData = mutableListOf()
                    productData.addAll(it)
                    productAdapter = HomeProductAdapter(
                        this@HomeNewFragment.requireActivity(),
                        productData,
                        ::onCLickProduct,
                        ::onLongCLickProduct
                    )
                    val spanCount = Temp.storeSettings?.data?.product_list_span_mobile ?: 2
                    val layoutManager = GridLayoutManager(requireContext(), spanCount)
                    binding.homeProductRecyclerView.layoutManager = layoutManager
                    binding.homeProductRecyclerView.adapter = productAdapter
                    val itemDecoration = GridSpacingItemDecoration(spanCount, 8, false)
                    binding.homeProductRecyclerView.clearItemDecorations()
                    binding.homeProductRecyclerView.addItemDecoration(itemDecoration)
                    productAdapter.notifyDataSetChanged()
                    binding.loadingLayout.hide()
                    binding.contentLayout.show()
                    productLoaded = true
                    binding.loadingProductLayout.hide()
                    setLoadMore(layoutManager)
                    checkIfAllLoaded()
                    binding.txtNoProduct.hide()
                    binding.homeProductRecyclerView.show()
                }
            }
        }

        binding.loadingProductLayout.show()
        lifecycleScope.launch {
            viewModel.productData.collectLatest { products ->
                loading = true
                if (products.isNullOrEmpty()) {
                    binding.loadingProductLayout.hide()
                    binding.homeProductRecyclerView3.hide()
                    binding.homeProductRecyclerView31.hide()
                    binding.txtNoProduct.show()
                } else {
                    pageNo++
                    if (products.size < ConstantVariable.LIST_LIMIT_30) loading = false
                    productData = mutableListOf()
                    productData.addAll(products)
                    productAdapter2 = HomeProductAdapter2(
                        this@HomeNewFragment.requireActivity(),
                        productData,
                        ::onCLickProduct,
                        ::onLongCLickProduct
                    )
                    val spanCount = Temp.storeSettings?.data?.product_list_span_mobile ?: 2
                    val layoutManager = GridLayoutManager(
                        requireContext(),
                        spanCount,
                        GridLayoutManager.HORIZONTAL,
                        false
                    )
                    binding.homeProductRecyclerView3.layoutManager = layoutManager
                    binding.homeProductRecyclerView3.adapter = productAdapter2

                    val itemDecoration =
                        GridSpacingItemDecoration2(spanCount, 8, true, isHorizontal = true)
                    binding.homeProductRecyclerView3.clearItemDecorations()
                    binding.homeProductRecyclerView3.addItemDecoration(itemDecoration)


                    productAdapter2.notifyDataSetChanged()
                    binding.loadingLayout.hide()
                    binding.contentLayout.show()
                    productLoaded = true
                    binding.loadingProductLayout.hide()
                    setLoadMore(layoutManager)
                    checkIfAllLoaded()
                    binding.txtNoProduct.hide()
                    binding.homeProductRecyclerView3.show()
                    binding.homeProductRecyclerView31.show()
                }
            }
        }

//        binding.loadingProductLayout2.show()
        lifecycleScope.launch {
            viewModel.sellingProducts.collectLatest {
                loading = true
                if (it.isNullOrEmpty()) {
                    binding.loadingProductLayout2.hide()
                    binding.homeProductRecyclerView2.hide()
                    binding.txtNoProduct.show()
                }
                Log.d("HOMEEE", "bindData: $it")
                if (!it.isNullOrEmpty()) {
                    pageNo++
                    if (it.size < ConstantVariable.LIST_LIMIT_30) loading = false
                    productData = mutableListOf()
                    productData.addAll(it)
                    productAdapter = HomeProductAdapter(
                        this@HomeNewFragment.requireActivity(),
                        productData,
                        ::onCLickProduct,
                        ::onLongCLickProduct
                    )
                    val spanCount = Temp.storeSettings?.data?.product_list_span_mobile ?: 2
                    val layoutManager = GridLayoutManager(requireContext(), spanCount)
                    binding.homeProductRecyclerView2.layoutManager = layoutManager
                    binding.homeProductRecyclerView2.adapter = productAdapter
                    val itemDecoration = GridSpacingItemDecoration(spanCount, 8, false)
                    binding.homeProductRecyclerView2.clearItemDecorations()
                    binding.homeProductRecyclerView2.addItemDecoration(itemDecoration)
                    productAdapter.notifyDataSetChanged()
                    binding.loadingLayout.hide()
                    binding.contentLayout.show()
                    productLoaded = true
                    binding.loadingProductLayout2.hide()
                    setLoadMore(layoutManager)
                    checkIfAllLoaded()
                    binding.txtNoProduct.hide()
                    binding.homeProductRecyclerView2.show()
                }
            }
        }
        lifecycleScope.launch {
            viewModel.categoryList.collectLatest {
                val categoryList = it
                if (!categoryList?.data.isNullOrEmpty()) {
                    binding.homeCategoryRecyclerView.apply {
                        if (categoryList?.data?.isEmpty() ?: false) {
                            isVisible = false
                            viewModel.getCategory()
                            checkIfAllLoaded()
                        } else {
                            isVisible = true
                            adapter = CategoryHomeAdapter(categoryList, context)
                            val paddingBorder =
                                resources.getDimensionPixelSize(R.dimen.home_horizontal_padding)
                            val paddingBetween =
                                resources.getDimensionPixelSize(R.dimen.home_horizontal_padding1)
                            clearItemDecorations()
                            val decorCategory =
                                HorizontalSpaceItemDecoration(paddingBetween, paddingBorder)
                            decorCategory?.let { decor -> addItemDecoration(decor) }
                        }
                    }
                }
            }
        }
        viewModel.headerBannerData.observe(viewLifecycleOwner) { headerList ->
            if (headerList.isNotEmpty()) {
                setHeaderBanners(headerList)
            }
        }

        viewModel.separatorBannerData.observe(viewLifecycleOwner) { separatorList ->
            Log.d("SEPARATOR_DEBUG", "Received Separators: $separatorList")

            if (separatorList.isNotEmpty()) {
                setSeparatorAdapter(separatorList)
            } else {
                Log.d("SEPARATOR_DEBUG", "Separator List is EMPTY!")
            }
        }




        lifecycleScope.launch {
            if (viewModel.allCollection.value.isNullOrEmpty()) {
                viewModel.getCollection()
            }
            checkIfAllLoaded()
            viewModel.allCollection.collect {
                if (it?.isNotEmpty() == true) {
                    binding.homeCollectionsRecyclerView.apply {
                        adapter = HomeCollectionAdapter(it, context = context)
                        clearItemDecorations()
                        layoutManager = GridLayoutManager(context, 2)
                        val padding =
                            resources.getDimensionPixelSize(R.dimen.home_horizontal_padding1)
                        addItemDecoration(GridSpacingItemDecoration(2, padding, true))
                    }
                }
            }
        }
    }

    private fun setHeaderBanners(headerBanners: List<BannerAttributes>) {

        if (headerBanners.isNotEmpty()) {
            binding.bannerView.show()
            setCarouselAdapter(headerBanners)
        } else {
            Log.d("BANNER_DEBUG", "No Header Banners Found, Hiding View")
            binding.bannerView.hide()
        }
    }

    private fun setSeparatorAdapter(separatorBanners: List<BannerAttributes>) {
        if (separatorBanners.isNotEmpty()) {
            binding.bannerView2.show()
            val vp = binding.bannerView2
            vp.setAdapter(SimpleAdapter(requireContext()) as BaseBannerAdapter<Any>)
            vp.setLifecycleRegistry(lifecycle)
            vp.create(separatorBanners.map { it.toCustomBean() })
        } else {
            binding.bannerView2.hide()
        }
    }


    private fun startAutoScroll() {
        lifecycleScope.launch {
            while (true) {
                delay(4000)
                if (bannerAdapter.itemCount > 0) {
                    scrollPosition = (scrollPosition + 1) % bannerAdapter.itemCount
                }
            }
        }
    }

    private fun checkIfAllLoaded() {
        binding.loadingLayout.isVisible =
            !(viewModel.isMarqueeLoaded.value || viewModel.isBannerLoaded.value || viewModel.isCategoryLoaded.value || viewModel.isProductLoaded.value || viewModel.isStaticCollectionLoaded.value && productLoaded)
        binding.contentLayout.isVisible =
            (viewModel.isMarqueeLoaded.value || viewModel.isBannerLoaded.value || viewModel.isCategoryLoaded.value || viewModel.isProductLoaded.value || viewModel.isStaticCollectionLoaded.value && productLoaded)
    }

    private fun showSortDrawer() {
        BottomSheetDialog(requireContext()).apply {
            val bindingSortDrawer = DrawerSortBinding.inflate(layoutInflater)
            setContentView(bindingSortDrawer.root)
            bindingSortDrawer.sortGroup.setNewChecked(context, viewModel.getSortViewId())
            show()
            bindingSortDrawer.closeButton.setOnClickListener { dismiss() }
            bindingSortDrawer.defaultSortLayout.setOnClickListener {
                bindingSortDrawer.sortGroup.setNewChecked(context, bindingSortDrawer.defaultSort.id)
                viewModel.setSortValue(bindingSortDrawer.defaultSortLayout.id)
            }
            bindingSortDrawer.newestLayout.setOnClickListener {
                bindingSortDrawer.sortGroup.setNewChecked(context, bindingSortDrawer.newest.id)
                viewModel.setSortValue(bindingSortDrawer.newest.id)
            }
            bindingSortDrawer.oldestLayout.setOnClickListener {
                bindingSortDrawer.sortGroup.setNewChecked(context, bindingSortDrawer.oldest.id)
                viewModel.setSortValue(bindingSortDrawer.oldest.id)
            }
            bindingSortDrawer.low2HighLayout.setOnClickListener {
                bindingSortDrawer.sortGroup.setNewChecked(context, bindingSortDrawer.low2High.id)
                viewModel.setSortValue(bindingSortDrawer.low2High.id)
            }
            bindingSortDrawer.high2LowLayout.setOnClickListener {
                bindingSortDrawer.sortGroup.setNewChecked(context, bindingSortDrawer.high2Low.id)
                viewModel.setSortValue(bindingSortDrawer.high2Low.id)
            }
            bindingSortDrawer.apply.setOnClickListener {
                applyFiltersAndSort()
                dismiss()
            }
            bindingSortDrawer.reset.setOnClickListener {
                resetFiltersAndSort()
                dismiss()
            }
        }
    }

    private fun applyFiltersAndSort() {
        lifecycleScope.launch {
            binding.loadingProductLayout.show()
            productData = mutableListOf()
            binding.sortFilterLayout.hide()
            viewModel.applyFilterAndSort()
            viewModel.applyPriceFilter()
            productAdapter.notifyDataSetChanged()
            binding.loadingProductLayout.hide()
            binding.sortFilterLayout.show()
        }
    }

    private fun resetFiltersAndSort() {
        viewModel.viewModelScope.launch {
            binding.loadingProductLayout.show()
            productData = mutableListOf()
            viewModel.resetSortAndFilters()
            viewModel.getProducts(DataStore(requireContext()).getUserToken())
            productAdapter.notifyDataSetChanged()
            binding.loadingProductLayout.hide()
            viewModel.productData.value?.toMutableList()?.let { productData = it }
        }
    }

    private fun showFilterDrawer() {
        BottomSheetDialog(requireContext()).apply {
            val bindingFilterDrawer = DrawerFilterBinding.inflate(layoutInflater)
            setContentView(bindingFilterDrawer.root)
            window?.setLayout(
                MATCH_PARENT, WRAP_CONTENT
            )
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
            show()
            bindingFilterDrawer.closeButton.setOnClickListener { dismiss() }
            bindingFilterDrawer.priceRangeSlider.apply {
                valueFrom = 0f   // Minimum value
                valueTo = 50000f // Maximum value (increased from 10,000)

                labelBehavior = LabelFormatter.LABEL_GONE
                var minPrice = viewModel._minPrice.value.toFloat()
                var maxPrice = viewModel._maxPrice.value.toFloat()

                // Ensure minPrice is at least 0
                if (minPrice < 0) minPrice = 0f
                // Ensure maxPrice is at most 50000
                if (maxPrice > 50000) maxPrice = 50000f
                if (maxPrice < minPrice) maxPrice = minPrice + 1000f

                setValues(minPrice, maxPrice)

                addOnChangeListener { slider, _, _ ->
                    val values = slider.values
                    var minPrice = values[0]
                    var maxPrice = values[1]

                    if (minPrice < 0) minPrice = 0f
                    if (maxPrice > 50000) maxPrice = 50000f
                    if (maxPrice < minPrice) maxPrice = minPrice + 1000f

                    bindingFilterDrawer.minPriceValue.text =
                        MyUtils.moneyFormatter(minPrice.toDouble())
                    bindingFilterDrawer.maxPriceValue.text =
                        MyUtils.moneyFormatter(maxPrice.toDouble())
                    viewModel._minPrice.value = minPrice.toInt()
                    viewModel._maxPrice.value = maxPrice.toLong()
                }
            }


            bindingFilterDrawer.categoryRecyclerView.layoutManager =
                LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false)
            lifecycleScope.launch {
                repeatOnLifecycle(Lifecycle.State.STARTED) {
                    viewModel.categoryList.collectLatest { categoryList ->
                        if (categoryList == null) {
                            viewModel.getCategory()
                        }
                        categoryList?.data?.let { categories ->
                            bindingFilterDrawer.categoryRecyclerView.adapter =
                                CategoryFilterAdapter(
                                    requireContext(),
                                    viewModel,
                                    categories.filter { it.name.isNotEmpty() })
                        }
                    }
                }
            }
            bindingFilterDrawer.apply.setOnClickListener {
                applyFiltersAndSort()
                dismiss()
            }
            bindingFilterDrawer.reset.setOnClickListener {
                resetFiltersAndSort()
                dismiss()
            }
        }
    }

//    private fun checkCartCount() {
//        val cartItem = DataStore(requireContext()).getCartListNew()
//        binding.txtCartCount.isVisible = true
//        if (!cartItem?.data.isNullOrEmpty()) binding.txtCartCount.text =
//            cartItem?.data?.size.toString()
//        else binding.txtCartCount.isVisible = false
//    }

    private fun shareToWp() {
        if (viewModel.selectedProductData.value.size == 1) whatsAppShareProductInfoWithImage()
        else whatsAppShareMultipleProductsImagesOnly()
//        else whatsAppShareAllImages()
    }

    private fun whatsAppShareMultipleProductsImagesOnly() {
        val selectedProducts = viewModel.selectedProductData.value ?: return

        if (selectedProducts.isEmpty()) {
            requireContext().toastInfo(requireContext().getString(R.string.no_product_selected))
            return
        }

        val productsWithImages = selectedProducts.filter {
            !it.thumbnail?.url?.trim().isNullOrEmpty()
        }

        if (productsWithImages.isEmpty()) {
            requireContext().toastInfo(requireContext().getString(R.string.no_product_image))
            return
        }

        lifecycleScope.launch {
            val loader = MyLoader()
            loader.init(requireContext())
            loader.show(requireContext().getString(R.string.wait))

            val shareImagesUris = mutableListOf<Uri>()

            val dataDone = lifecycleScope.launch(Dispatchers.IO) {
                for (product in productsWithImages) {
                    val fileName =
                        product.thumbnail.name?.trim()?.replace(".", "") ?: "supersourcing"
                    val imagePath = downloadImageKotlinStock(product.thumbnail.url, "$fileName.png")
                    if (imagePath != null) {
                        shareImagesUris.add(Uri.parse(imagePath))
                    }
                }
            }

            dataDone.join()
            loader.dismiss()

            if (shareImagesUris.isNotEmpty()) {
                try {
                    val shareIntent = Intent().apply {
                        action = Intent.ACTION_SEND_MULTIPLE
                        setPackage(packageType)
                        type = "image/*"
                        putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(shareImagesUris))
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    requireContext().startActivity(shareIntent)
                } catch (ex: Exception) {
                    MyUtils.toastWarning(
                        requireContext(),
                        requireContext().getString(R.string.please_install_whatsapp)
                    )
                }
            } else {
                requireContext().toastInfo(requireContext().getString(R.string.no_product_image))
            }
        }
    }


    private fun checkConditions(appPackage: String) {
        packageType = appPackage
        if (requireContext().isAppInstalled(packageType)) {
            if (requireContext().isNetworkAvailable()) shareToWp()
            else requireContext().toastInfo(requireContext().getString(R.string.check_network))
        } else requireContext().toastInfo(requireContext().getString(R.string.please_install_whatsapp))/*packageType=appPackage
        if(mContext.isAppInstalled(packageType)) {
            if(mContext.isNetworkAvailable())
                checkPermission()
            else
                mContext.showToast(mContext.getString(R.string.check_network))
        }else
            mContext.showToast(mContext.getString(R.string.please_install_whatsapp))*/
    }

    private fun whatsAppShareProductInfoWithImage() {
        if (viewModel.selectedProductData.value.get(0)?.thumbnail?.url?.trim().isNullOrEmpty()) {
            requireContext().toastInfo(requireContext().getString(R.string.no_product_image))
            return
        }
        lifecycleScope.launch {
            val msg = MyUtils.makeShareText(mutableListOf(viewModel.selectedProductData.value[0]))
            var imagePath: String? = null
            val loader = MyLoader()
            loader.init(requireContext())
            loader.show(requireContext().getString(R.string.wait))
            val dataDone = lifecycleScope.launch(Dispatchers.IO) {
                var fileName = "supersourcing"
                if (!viewModel.selectedProductData.value[0].thumbnail.name.trim()
                        .isNullOrEmpty()
                ) fileName =
                    viewModel.selectedProductData.value[0].thumbnail.name.trim().replace(".", "")
                imagePath = downloadImageKotlinStock(
                    viewModel.selectedProductData.value[0].thumbnail.url, "$fileName.png"
                )
            }
            dataDone.join()
            loader.dismiss()
            if (imagePath != null) {
                try {
                    val shareIntent = Intent()
                    shareIntent.action = Intent.ACTION_SEND
                    shareIntent.setPackage(packageType)
                    shareIntent.putExtra(Intent.EXTRA_TEXT, msg)
                    shareIntent.putExtra(Intent.EXTRA_STREAM, Uri.parse(imagePath))
                    shareIntent.type = "image/*"
                    shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    requireContext().startActivity(shareIntent)
                } catch (ex: Exception) {
                    MyUtils.toastWarning(
                        requireContext(),
                        requireContext().getString(R.string.please_install_whatsapp)
                    )
                }
            }

        }
    }

    private fun whatsAppShareAllImages() {
        lifecycleScope.launch {
            var loader = MyLoader()
            loader.init(requireContext())
            loader.show(requireContext().getString(R.string.wait))
            var imageArrayList = arrayListOf<Uri>()
            viewModel.selectedProductData.value.forEach {
                val imageUrl = it.thumbnail.url.trim()
                if (!imageUrl.isNullOrEmpty()) {
                    val dataDone = lifecycleScope.launch(Dispatchers.IO) {
                        var fileName = "supersourcing"
                        if (!it.thumbnail.name?.trim().isNullOrEmpty()) fileName =
                            it.thumbnail.name?.trim()?.replace(".", "").toString() + Math.random()
                        val dataImage = downloadImageKotlinStock(
                            imageUrl, "$fileName.png"
                        )
                        if (!dataImage.isNullOrEmpty()) imageArrayList.add(Uri.parse(dataImage))
                    }
                    dataDone.join()
                }
            }
            loader.dismiss()

            if (!imageArrayList.isNullOrEmpty()) {
                try {
                    val shareIntent = Intent()
                    shareIntent.action = Intent.ACTION_SEND_MULTIPLE
                    shareIntent.setPackage(packageType)
                    shareIntent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, imageArrayList)
                    shareIntent.type = "image/*"
                    shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    requireContext().startActivity(shareIntent)
                } catch (ex: Exception) {
                    MyUtils.toastWarning(
                        requireContext(),
                        requireContext().getString(R.string.please_install_whatsapp)
                    )
                }
            }
        }

    }

    private fun downloadImageKotlinStock(path: String, fileName: String): String? {
        return try {
            val url = URL(path)
            // val bitmap = BitmapFactory.decodeStream(url.openConnection().getInputStream())
            val byteArray = url.readBytes()
            val bitmap = BitmapFactory.decodeByteArray(byteArray, 0, byteArray.size)
            return requireContext().saveBitmapImage(bitmap, fileName)
        } catch (ex: Exception) {
            null
        }
    }

    override fun onResume() {
        super.onResume()
        binding.swiper.isRefreshing = false
        if (viewModel.productData.value == null) {
            viewModel.resetSortAndFilters()
            lifecycleScope.launch {
                viewModel.getProducts(DataStore(requireContext()).getUserToken())
            }
        }
//        checkCartCount()
    }

    private fun setCarouselAdapter(bannerList: List<BannerAttributes>) {

        val layoutParams =
            LinearLayout.LayoutParams(MATCH_PARENT, getScreenHeightBasedOnRatio(requireContext()))

        val vp = binding.bannerView

        vp.layoutParams = layoutParams
        vp.setPageStyle(PageStyle.MULTI_PAGE)

        vp.setPageMargin(0).setRevealWidth(0)

        vp.setIndicatorSliderWidth(10, 12)
        vp.setIndicatorSlideMode(IndicatorSlideMode.SMOOTH)
        vp.setIndicatorSliderRadius(10, 14)

        vp.setIndicatorStyle(IndicatorStyle.CIRCLE).setIndicatorSliderColor(
            requireActivity().getColor(R.color.grey),
            requireActivity().getColor(R.color.client_color),
        )

        val temp = bannerList.filter {
            it.type == "HEADER" || it.type == "SEPARATOR"
        }
        val customBeans = temp.map {
            it.toCustomBean()
        }

        vp.apply {
            adapter = SimpleAdapter(requireContext()) as BaseBannerAdapter<Any>
            setLifecycleRegistry(lifecycle)
            isClickable = true
        }.create(customBeans)

    }


    fun getScreenWidth(context: Context): Int {
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val displayMetrics = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(displayMetrics)
        return displayMetrics.widthPixels
    }

}


class SimpleAdapter(val context: Context) : BaseBannerAdapter<CustomBean>() {

    override fun bindData(
        holder: BaseViewHolder<CustomBean>, data: CustomBean?, position: Int, pageSize: Int
    ) {
        val imageStart: ImageView = holder.findViewById(R.id.bannerImageSlider)
        Glide.with(context).load(data!!.bannerAttributes.desktop_thumbnail.url)
            .placeholder(R.drawable.svg_loading_text).error(
                R.drawable.broken_image
            ).into(imageStart)

        imageStart.setOnClickListener {
            Log.d("HOmeFRag", "bindData: ${data.bannerAttributes.action}")
            when (data!!.bannerAttributes.action) {
                linkType -> {
                    //Intent Browser with Link
                    val i = Intent(Intent.ACTION_VIEW)
                    i.data = Uri.parse(data.bannerAttributes.desktop_thumbnail.url);
                    context.startActivity(i);
                }

                collectionType -> {
                    //Show Intent Collection Listing
                    Selections.selectedCollectionID = data.bannerAttributes.data.toIntOrNull()
                    context.startActivity(Intent(context, CollectionActivity::class.java))

                }

                productType -> {
                    //Show Intent Product Info Page
                    val intent = Intent(context, ProductInfoActivity::class.java)
                    intent.putExtra("pid", data.bannerAttributes.data)
                    context.startActivity(intent)
                }
            }

        }
//        holder.setImageResource(R.id.banner_image, data[position])
    }

    override fun getLayoutId(viewType: Int): Int {
        return R.layout.banner_image_slider;
    }

}

data class CustomBean(
    val bannerAttributes: BannerAttributes,
    var imageDescription: String? = null,

    )