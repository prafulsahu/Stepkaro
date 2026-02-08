package com.socialsellers.stepkaro.adapters

import android.annotation.SuppressLint
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.LinearLayout
import androidx.core.view.isVisible
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleCoroutineScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.slider.LabelFormatter
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.Temp.storeSettings
import com.socialsellers.stepkaro.activity.ProductInfoActivity
import com.socialsellers.stepkaro.activity.globals.CategoryAllActivity
import com.socialsellers.stepkaro.adapters.category.CategoryHomeAdapter
import com.socialsellers.stepkaro.adapters.product.SelectionHelperForProduct
import com.socialsellers.stepkaro.databinding.CardProductBinding
import com.socialsellers.stepkaro.databinding.DrawerFilterBinding
import com.socialsellers.stepkaro.databinding.DrawerSortBinding
import com.socialsellers.stepkaro.databinding.HomeBaseBannerBinding
import com.socialsellers.stepkaro.databinding.HomeBaseCategoryBinding
import com.socialsellers.stepkaro.databinding.HomeBaseCollectionBinding
import com.socialsellers.stepkaro.databinding.HomeBaseSortFilterBinding
import com.socialsellers.stepkaro.frags.HomeVM
import com.socialsellers.stepkaro.models.product.all.ProductListItem
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.GridSpacingItemDecoration
import com.socialsellers.stepkaro.utils.HorizontalSpaceItemDecoration
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.MyUtils.clearItemDecorations
import com.socialsellers.stepkaro.utils.MyUtils.hide
import com.socialsellers.stepkaro.utils.MyUtils.setNewChecked
import com.socialsellers.stepkaro.utils.MyUtils.show
import com.socialsellers.stepkaro.utils.addImageBaseUrl
import com.socialsellers.stepkaro.utils.isNetworkAvailable
import com.socialsellers.stepkaro.utils.toastError
import com.squareup.picasso.Picasso
import kotlinx.coroutines.launch

// this is use for smooth scrolling
data class HomeItem(val viewType: ViewType)
enum class ViewType {
    CATEGORY, BANNER, COLLECTION, SORT_FILTER, PRODUCT
}

class DiffCallback : DiffUtil.ItemCallback<HomeItem>() {
    override fun areItemsTheSame(oldItem: HomeItem, newItem: HomeItem): Boolean {
        return oldItem.viewType == newItem.viewType
    }

    override fun areContentsTheSame(oldItem: HomeItem, newItem: HomeItem): Boolean {
        return oldItem == newItem
    }
}

class HomeBaseRecyclerViewAdapter(
    val viewModel: HomeVM,
    val context: FragmentActivity,
    val lifecycleScope: LifecycleCoroutineScope,
    val checkIfAllLoaded: () -> Unit,
    val token: String = DataStore(context).getUserToken()
) : ListAdapter<HomeItem, RecyclerView.ViewHolder>(DiffCallback()) {
    private var selectionHelperForProduct = SelectionHelperForProduct(lifecycleScope)
    private var productData: MutableList<ProductListItem> = mutableListOf()
    val items = listOf(
        HomeItem(ViewType.CATEGORY),
        HomeItem(ViewType.BANNER),
        HomeItem(ViewType.COLLECTION),
        HomeItem(ViewType.SORT_FILTER)
    )
    val spanCount: Int

    init {
        setHasStableIds(true)
        viewModel.viewModelScope.launch {
            viewModel.productData.collect {
                it?.let { products ->
                    productData.addAll(products)
                }
                checkIfAllLoaded()
            }
        }
        spanCount = storeSettings?.data?.product_list_span_mobile ?: 3
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    override fun getItemViewType(position: Int): Int {
        if (position in items.indices)
            return items[position].viewType.ordinal
        return ViewType.PRODUCT.ordinal

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (ViewType.values()[viewType]) {
            ViewType.CATEGORY -> HomeBaseCategoryVH(
                HomeBaseCategoryBinding.inflate(
                    inflater,
                    parent,
                    false
                )
            )

            ViewType.BANNER -> HomeBaseBannerViewHolder(
                HomeBaseBannerBinding.inflate(
                    inflater,
                    parent,
                    false
                )
            )

            ViewType.COLLECTION -> HomeBaseCollVH(
                HomeBaseCollectionBinding.inflate(
                    inflater,
                    parent,
                    false
                )
            )

            ViewType.SORT_FILTER -> HomeBaseSFVH(
                HomeBaseSortFilterBinding.inflate(
                    inflater,
                    parent,
                    false
                )
            )

            ViewType.PRODUCT -> {
                val holder = HomeBaseProductViewHolder.create(context)
                holder
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is HomeBaseCategoryVH -> setCategory(holder)
//            is HomeBaseBannerViewHolder -> setBanner(holder)
            is HomeBaseCollVH -> setCollection(holder)
            is HomeBaseSFVH -> setFilterSort(holder)
            is HomeBaseProductViewHolder -> setProduct(holder, (position - items.size) * 3)
        }
    }

    private fun setProduct(holder: HomeBaseProductViewHolder, startPositionForList: Int) {
        if (!productData.isNullOrEmpty()) {
            for (i in 0 until spanCount) {
                val positionInList = startPositionForList + i
                if (positionInList in productData.indices) {
                    holder.layout.productCardList[positionInList % 3].root.show()
                    val product = productData[positionInList]
                    val bind = holder.layout.productCardList[positionInList % 3]
                    setData(product, bind, positionInList)
                } else {
                    holder.layout.productCardList[positionInList % 3].root.hide()
                }
            }
//                val fragment = ShareProductsFragment(adapter = )
//                context.supportFragmentManager.beginTransaction()
//                    .replace(R.id.shareFragment, fragment)
//                    .commit()
        }
    }

    fun setData(
        item: ProductListItem, bind: CardProductBinding, position: Int
    ) {
        bind.selectedIcon.isVisible =
            selectionHelperForProduct.isSelectionMode.value && selectionHelperForProduct.selectedItems.contains(
                item
            )
        if (!item.variants.isNullOrEmpty()) {
            bind.price.text = "₹ ${item?.variants?.get(0)?.price}"
            val totalStock = item?.variants?.sumOf { it.quantity } ?: 0
            if (totalStock > 0) bind.stock.text = "$totalStock Left"
            else bind.stock.text = "0ut of Stock"
        } else {
            bind.price.text = ""
            bind.stock.text = "0ut of Stock"
        }


//        bind.price.isVisible =
//            storeSettings?.data?.is_pricing_enabled ?: true
        bind.price.show()
        bind.productName.text = item?.name
        bind.productName2.text = item?.name
        Picasso.get().load(item?.thumbnail?.url.addImageBaseUrl())
            .placeholder(R.drawable.ic_launcher_foreground).into(bind.productImage)

        bind.root.setOnClickListener {
            if (selectionHelperForProduct.isSelectionMode.value) {
                selectionHelperForProduct.changeSelection(item, position, ::notifyItemChanged)
            } else {
                if (context.isNetworkAvailable()) {
                    val intent = Intent(context, ProductInfoActivity::class.java)
                    intent.putExtra("pid", "${item!!.id}")
                    context.startActivity(intent)
                } else context.toastError(context.getString(R.string.check_network))
            }
        }

        bind.root.setOnLongClickListener {
            if (selectionHelperForProduct.isSelectionMode.value) {
                selectionHelperForProduct.changeSelection(item, position, ::notifyItemChanged)
            } else {
                selectionHelperForProduct.selectedItems.add(item!!)
                selectionHelperForProduct._isSelectionMode.value = true
                selectionHelperForProduct._isListChanged.value = true
                notifyItemChanged(position)
            }
            true
        }
    }

    private fun setCollection(holder: HomeBaseCollVH) {
        val bind = holder.binding
        viewModel.viewModelScope.launch {
            if (viewModel.allCollection.value.isNullOrEmpty()) {
                viewModel.getCollection()
            }
            checkIfAllLoaded()
            viewModel.allCollection.collect {
                if (it?.isNotEmpty() == true) {
                    bind.staticCollRv.apply {
                        adapter = HomeCollectionAdapter(it, context = context)
                        clearItemDecorations()
                        layoutManager = GridLayoutManager(context, 2)
                        val padding =
                            resources.getDimensionPixelSize(R.dimen.home_horizontal_padding)
                        addItemDecoration(GridSpacingItemDecoration(2, padding, true))
                    }
                }
            }
        }

    }

//    private fun setBanner(holder: HomeBaseBannerViewHolder) {
//        val bind = holder.binding
//        viewModel.viewModelScope.launch {
//            viewModel.bannerData.collect { bannerList ->
//                if (bannerList.isNullOrEmpty()) {
//                    viewModel.getBannerData()
//                    checkIfAllLoaded()
//                } else {
//                    if (!bannerList.isNullOrEmpty()) {
////            pager.adapter = BannerAdapter(bannerList, requireContext())
////            indicator.setViewPager(pager)
//                        bind.imagesliderLayout.show()
//                        /*  val bannerImageList = mutableListOf<SlideModel>()
//                          bannerList.forEach { bd ->
//                              bannerImageList.add(
//                                  SlideModel(
//                                      ApiInstance.DOMAIN + bd.attributes.mobile_banner.data.attributes.url,
//                                      ScaleTypes.CENTER_CROP
//                                  ),
//                              )
//                          }
//                          val imageSlider = bind.imageSlider
//                          imageSlider.setImageList(bannerImageList)*/
//
//                        bind.mobileBannerRV.apply {
//                            layoutManager =
//                                LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
//                            adapter = BannerAdapter(context, bannerList)
//                            clearItemDecorations()
//                            val padding =
//                                resources.getDimensionPixelSize(R.dimen.home_horizontal_padding)
//                            val paddingBetween =
//                                resources.getDimensionPixelSize(R.dimen.home_horizontal_padding_half)
//                            holder.decorBanner =
//                                HorizontalSpaceItemDecoration(paddingBetween, padding)
//                            holder.decorBanner?.let { decor -> addItemDecoration(decor) }
////                playCarousel()
//                        }
//                        /*imageSlider.setItemClickListener(object : ItemClickListener {
//                            override fun doubleClick(position: Int) {
//
//                            }
//
//                            override fun onItemSelected(position: Int) {
//                                MyUtils.toastWarning(
//                                    requireContext(),
//                                    "${bannerList[position].attributes.type}: ${bannerList[position].attributes.data}"
//                                )
//                            }
//                        })
//                        Testing Carousel
//                        val clm = CarouselLayoutManager(CarouselLayoutManager.HORIZONTAL,true);
//                        bind.bannerRV.layoutManager = clm
//                        bind.bannerRV.adapter = BannerAdapter(it, requireContext())
//                        End Test*/
//                    } else bind.imagesliderLayout.hide()
//                }
//            }
//        }
//    }


    @SuppressLint("NotifyDataSetChanged")
    private fun setFilterSort(holder: HomeBaseSFVH) {
        val bind = holder.binding
        fun applyFiltersAndSort() {
            lifecycleScope.launch {
                bind.loadingProductLayout.show()
                productData = mutableListOf()
                bind.sortFilterLayout.hide()
                viewModel.applyFilterAndSort()
                notifyDataSetChanged()
                bind.loadingProductLayout.hide()
                bind.sortFilterLayout.show()
            }
        }

        fun resetFiltersAndSort() {
            viewModel.viewModelScope.launch {
                bind.loadingProductLayout.show()
                productData = mutableListOf()
                viewModel.resetSortAndFilters()
                viewModel.getProducts(DataStore(context).getUserToken())
                notifyDataSetChanged()
                bind.loadingProductLayout.hide()
                viewModel.productData.value?.toMutableList()?.let { productData = it }
            }
        }

        fun showFilterDrawer() {
            BottomSheetDialog(context).apply {
                val bindingFilterDrawer = DrawerFilterBinding.inflate(layoutInflater)
                setContentView(bindingFilterDrawer.root)
                window?.setLayout(
                    MATCH_PARENT,
                    WRAP_CONTENT
                )
                behavior.state = BottomSheetBehavior.STATE_EXPANDED
                show()
                bindingFilterDrawer.closeButton.setOnClickListener { dismiss() }
                bindingFilterDrawer.priceRangeSlider.apply {
                    labelBehavior = LabelFormatter.LABEL_GONE
                    setValues(0f, 0f)
                    addOnChangeListener { slider, _, _ ->
                        val values = slider.values
                        val minPrice = values[0]
                        val maxPrice = values[1]
                        bindingFilterDrawer.minPriceValue.text =
                            MyUtils.moneyFormatter(minPrice.toDouble())
                        bindingFilterDrawer.maxPriceValue.text =
                            MyUtils.moneyFormatter(maxPrice.toDouble())
                        viewModel._minPrice.value = minPrice.toInt()
                        viewModel._maxPrice.value = maxPrice.toLong()
                    }
                    setValues(
                        viewModel._minPrice.value.toFloat(),
                        viewModel._maxPrice.value.toFloat()
                    )
                    val bottomButtonsLayout = bindingFilterDrawer.bottomButtonsLayout
                    setOnShowListener { dialog ->
                        val bottomSheet =
                            (dialog as BottomSheetDialog).findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
                        val behavior = bottomSheet?.let { BottomSheetBehavior.from(it) }
                        behavior?.peekHeight = bottomButtonsLayout.height
                    }
                }
                bindingFilterDrawer.categoryRecyclerView.layoutManager =
                    LinearLayoutManager(context, RecyclerView.VERTICAL, false)
                viewModel.viewModelScope.launch {
                    repeatOnLifecycle(Lifecycle.State.STARTED) {
                        viewModel.categoryList.collect { categoryList ->
                            categoryList?.data?.let { categories ->
//                                bindingFilterDrawer.categoryRecyclerView.adapter =
//                                    CategoryFilterAdapter(
//                                        context, viewModel,
//                                        categories.filter { it.name.isNotEmpty() })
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

        fun showSortDrawer() {
            BottomSheetDialog(context).apply {
                val bindingSortDrawer = DrawerSortBinding.inflate(layoutInflater)
                setContentView(bindingSortDrawer.root)
                bindingSortDrawer.sortGroup
                    .setNewChecked(context, viewModel.getSortViewId())
                show()
                bindingSortDrawer.closeButton.setOnClickListener { dismiss() }
                bindingSortDrawer.defaultSortLayout.setOnClickListener {
                    bindingSortDrawer.sortGroup
                        .setNewChecked(context, bindingSortDrawer.defaultSort.id)
                    viewModel.setSortValue(bindingSortDrawer.defaultSortLayout.id)
                }
                bindingSortDrawer.newestLayout.setOnClickListener {
                    bindingSortDrawer.sortGroup
                        .setNewChecked(context, bindingSortDrawer.newest.id)
                    viewModel.setSortValue(bindingSortDrawer.newest.id)
                }
                bindingSortDrawer.oldestLayout.setOnClickListener {
                    bindingSortDrawer.sortGroup
                        .setNewChecked(context, bindingSortDrawer.oldest.id)
                    viewModel.setSortValue(bindingSortDrawer.oldest.id)
                }
                bindingSortDrawer.low2HighLayout.setOnClickListener {
                    bindingSortDrawer.sortGroup
                        .setNewChecked(context, bindingSortDrawer.low2High.id)
                    viewModel.setSortValue(bindingSortDrawer.low2High.id)
                }
                bindingSortDrawer.high2LowLayout.setOnClickListener {
                    bindingSortDrawer.sortGroup
                        .setNewChecked(context, bindingSortDrawer.high2Low.id)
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

        bind.sortLayout.setOnClickListener { showSortDrawer() }
        bind.filterLayout.setOnClickListener { showFilterDrawer() }
        bind.sortFilterLayout.show()
    }

    private fun setCategory(holder: HomeBaseCategoryVH) {
        val bind = holder.binding
        viewModel.viewModelScope.launch {
            viewModel.categoryList.collect { categoryList ->
                bind.categoryRv.apply {
                    if (categoryList?.data.isNullOrEmpty()) {
                        isVisible = false
                        viewModel.getCategory()
                        checkIfAllLoaded()
                    } else {
                        isVisible = true
                        adapter = CategoryHomeAdapter(categoryList, context)
                        val paddingBorder =
                            resources.getDimensionPixelSize(R.dimen.home_horizontal_padding)
                        val paddingBetween =
                            resources.getDimensionPixelSize(R.dimen.home_horizontal_padding_half)
                        clearItemDecorations()
                        holder.decorCategory =
                            HorizontalSpaceItemDecoration(paddingBetween, paddingBorder)
                        holder.decorCategory?.let { decor -> addItemDecoration(decor) }
                    }
                }
            }
        }
        bind.cardAllCategory.setOnClickListener {
            context.startActivity(Intent(context, CategoryAllActivity::class.java))
        }
    }

    override fun getItemCount(): Int {
        return items.size + (productData.size + 2) / 3
    }

    class HomeBaseCategoryVH(val binding: HomeBaseCategoryBinding) :
        RecyclerView.ViewHolder(binding.root) {
        init {
            setIsRecyclable(false)
        }

        var decorCategory: RecyclerView.ItemDecoration? = null
    }

    class HomeBaseBannerViewHolder(val binding: HomeBaseBannerBinding) :
        RecyclerView.ViewHolder(binding.root) {
        init {
            setIsRecyclable(false)
        }

        var decorBanner: RecyclerView.ItemDecoration? = null
    }

    class HomeBaseCollVH(val binding: HomeBaseCollectionBinding) :
        RecyclerView.ViewHolder(binding.root) {
        init {
            setIsRecyclable(false)
        }
    }

    class HomeBaseSFVH(val binding: HomeBaseSortFilterBinding) :
        RecyclerView.ViewHolder(binding.root) {
        init {
            setIsRecyclable(false)
        }
    }

    class HomeBaseProductViewHolder private constructor(
        val context: FragmentActivity,
        val layout: Layouts
    ) :
        RecyclerView.ViewHolder(layout.linearLayout) {
        init {
            setIsRecyclable(false)
        }

        data class Layouts(
            val linearLayout: LinearLayout,
            val productCardList: List<CardProductBinding> = emptyList()
        )

        companion object {
            fun create(context: FragmentActivity): HomeBaseProductViewHolder {
                val linearLayout = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT)
                    setPadding(
                        context.resources.getDimensionPixelSize(R.dimen.home_horizontal_padding),
                        0,
                        context.resources.getDimensionPixelSize(R.dimen.home_horizontal_padding),
                        0
                    )
                }

                // LayoutInflater to inflate the card_product views
                val inflater = LayoutInflater.from(context)

                // Dimensions in pixels
                val spacing = context.resources.getDimensionPixelSize(R.dimen.home_product_spacing)
                val cardWidth =
                    (context.resources.displayMetrics.widthPixels - 3 * spacing - context.resources.getDimensionPixelSize(
                        R.dimen.home_horizontal_padding
                    )) / 3
                val productListCard = mutableListOf<CardProductBinding>()
                for (i in 0 until (storeSettings?.data?.product_list_span_mobile ?: 3)) {
                    val cardView = CardProductBinding.inflate(inflater, linearLayout, false).apply {
                        root.layoutParams =
                            LinearLayout.LayoutParams(cardWidth, WRAP_CONTENT).apply {
                                if (i > 0) {
                                    setMargins(spacing, 0, 0, 0)
                                }
                            }
                    }
                    productListCard.add(cardView)
                    linearLayout.addView(cardView.root)
                }
                return HomeBaseProductViewHolder(
                    context, layout =
                    Layouts(linearLayout = linearLayout, productCardList = productListCard)
                )
            }
        }
    }


}


