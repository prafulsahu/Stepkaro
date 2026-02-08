package com.socialsellers.stepkaro.activity.globals

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.Selections
import com.socialsellers.stepkaro.Temp
import com.socialsellers.stepkaro.adapters.filter.CategoryFilterAdapter2
import com.socialsellers.stepkaro.adapters.home.HomeProductAdapter
import com.socialsellers.stepkaro.adapters.product.ProductAdapter
import com.socialsellers.stepkaro.databinding.ActivityCollectionBinding
import com.socialsellers.stepkaro.databinding.DrawerFilterBinding
import com.socialsellers.stepkaro.databinding.DrawerSortBinding
import com.socialsellers.stepkaro.frags.HomeVM
import com.socialsellers.stepkaro.models.product.all.ProductListItem
import com.socialsellers.stepkaro.utils.GridSpacingItemDecoration
import com.socialsellers.stepkaro.utils.MyUtils.clearItemDecorations
import com.socialsellers.stepkaro.utils.MyUtils.hide
import com.socialsellers.stepkaro.utils.MyUtils.show
import com.socialsellers.stepkaro.utils.textChanges
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class CollectionActivity : AppCompatActivity() {

    private lateinit var bind: ActivityCollectionBinding
    private lateinit var viewModel: HomeVM
    private lateinit var adapter: ProductAdapter
    private lateinit var productAdapter: HomeProductAdapter
    private var productData: MutableList<ProductListItem> = mutableListOf()
    private var firstTime = true

    private var minPrice: Int = 0
    private var maxPrice: Int = 50000
    private var selectedSort: String = ""
    private var selectedCategoryId: Int? = null  // Added for category filtering

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        bind = ActivityCollectionBinding.inflate(layoutInflater)
        setContentView(bind.root)

        viewModel = ViewModelProvider(this)[HomeVM::class.java]

        val collectionId = Selections.selectedCollectionID
        if (collectionId == null) {
            finish()
            return
        }

        setupRecyclerView()
        setSearchView()
        fetchCollectionProducts(collectionId)

        // Set click listeners for sorting and filtering
        bind.sortLayout.setOnClickListener { showSortDrawer() }
        bind.filterLayout.setOnClickListener { showFilterDrawer() }

        bind.swiperCollection.setOnRefreshListener {
            fetchCollectionProducts(collectionId)
        }

        bind.backbtn.setOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        val spanCount = Temp.storeSettings?.data?.product_list_span_mobile ?: 2
        val itemDecoration = GridSpacingItemDecoration(spanCount, 24, false)
        bind.collectionRv.layoutManager = GridLayoutManager(this, spanCount)
        bind.collectionRv.clearItemDecorations()
        bind.collectionRv.addItemDecoration(itemDecoration)
    }

    private fun fetchCollectionProducts(collectionId: Int) {
        bind.swiperCollection.isRefreshing = true

        lifecycleScope.launch {
            viewModel.getCollection(collectionId)
            viewModel.collectionList.collect { response ->
                if (response != null) {
                    bind.tagText.text = response.data?.collection?.name ?: "Tags"
                    var products = response.data?.products ?: emptyList()

                    // Apply selected category filter (multiple categories)
                    val selectedCategoryIds = viewModel.getSelectedCategoryIds()  // Get multiple selected categories
                    if (selectedCategoryIds.isNotEmpty()) {
                        products = products.filter { product ->
                            selectedCategoryIds.contains(product.CategoryId)
                        }
                    }

                    // Apply price filter
                    products = products.filter { product ->
                        val price: Int = product.variants?.firstOrNull()?.price?.toInt() ?: Int.MAX_VALUE
                        price in minPrice..maxPrice
                    }
                    viewModel.updateFullProductList(products)
                    // Apply sorting
                    val dateFormatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
                    products = when (selectedSort) {
                        "newest" -> products.sortedByDescending {
                            try { dateFormatter.parse(it.createdAt)?.time ?: 0L } catch (e: Exception) { 0L }
                        }
                        "low_to_high" -> products.sortedBy { it.variants?.firstOrNull()?.price?.toInt() ?: Int.MAX_VALUE }
                        "high_to_low" -> products.sortedByDescending { it.variants?.firstOrNull()?.price?.toInt() ?: Int.MIN_VALUE }
                        else -> products
                    }

                    if (products.isEmpty()) {
                        bind.collectionRv.hide()
                        bind.txtNoProduct.show()
                        bind.nothingLayout.show()
                    } else {
                        adapter = ProductAdapter(products, this@CollectionActivity, lifecycleScope)
                        bind.collectionRv.adapter = adapter
                        bind.collectionRv.show()
                        bind.txtNoProduct.hide()
                        bind.nothingLayout.hide()
                        bind.shareFragment.show()
                    }

                    bind.swiperCollection.isRefreshing = false
                } else {
                    bind.collectionRv.hide()
                    bind.nothingLayout.hide()
                    bind.txtNoProduct.hide()
                    bind.swiperCollection.isRefreshing = false
                }
            }
        }
    }



    private fun showSortDrawer() {
        val dialog = BottomSheetDialog(this)
        val bindingSortDrawer = DrawerSortBinding.inflate(layoutInflater)
        dialog.setContentView(bindingSortDrawer.root)

        val bottomSheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        val behavior = BottomSheetBehavior.from(bottomSheet!!)
        behavior.state = BottomSheetBehavior.STATE_EXPANDED

        dialog.show()

        // Set selected sort option in RadioGroup
        when (selectedSort) {
            "newest" -> bindingSortDrawer.sortGroup.check(R.id.newest)
            "oldest" -> bindingSortDrawer.sortGroup.check(R.id.oldest)
            "low_to_high" -> bindingSortDrawer.sortGroup.check(R.id.low2High)
            "high_to_low" -> bindingSortDrawer.sortGroup.check(R.id.high2Low)
            "default" -> bindingSortDrawer.sortGroup.check(R.id.defaultSort)
        }

        bindingSortDrawer.closeButton.setOnClickListener { dialog.dismiss() }

        // Click listeners for each layout to update the corresponding RadioButton
        bindingSortDrawer.defaultSortLayout.setOnClickListener {
            bindingSortDrawer.sortGroup.check(R.id.defaultSort)
        }
        bindingSortDrawer.newestLayout.setOnClickListener {
            bindingSortDrawer.sortGroup.check(R.id.newest)
        }
        bindingSortDrawer.oldestLayout.setOnClickListener {
            bindingSortDrawer.sortGroup.check(R.id.oldest)
        }
        bindingSortDrawer.low2HighLayout.setOnClickListener {
            bindingSortDrawer.sortGroup.check(R.id.low2High)
        }
        bindingSortDrawer.high2LowLayout.setOnClickListener {
            bindingSortDrawer.sortGroup.check(R.id.high2Low)
        }

        // Apply Button Click - Save selection
        bindingSortDrawer.apply.setOnClickListener {
            selectedSort = when (bindingSortDrawer.sortGroup.checkedRadioButtonId) {
                R.id.newest -> "newest"
                R.id.oldest -> "oldest"
                R.id.low2High -> "low_to_high"
                R.id.high2Low -> "high_to_low"
                else -> "default"
            }
            fetchCollectionProducts(Selections.selectedCollectionID ?: -1)
            dialog.dismiss()
        }

        // Reset Filters
        bindingSortDrawer.reset.setOnClickListener {
            bindingSortDrawer.sortGroup.check(R.id.defaultSort)
            selectedSort = "default"
            fetchCollectionProducts(Selections.selectedCollectionID ?: -1)
            dialog.dismiss()
        }
    }



    private fun resetFiltersAndSort() {
        viewModel.viewModelScope.launch {
            productData.clear()
            viewModel.resetSortAndFilters()
            minPrice = 0
            maxPrice = 50000
            fetchCollectionProducts(Selections.selectedCollectionID ?: -1)
            adapter.notifyDataSetChanged()
        }

    }


    private fun showFilterDrawer() {
        val dialog = BottomSheetDialog(this)
        val bindingFilterDrawer = DrawerFilterBinding.inflate(layoutInflater)
        dialog.setContentView(bindingFilterDrawer.root)

        val bottomSheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        val behavior = BottomSheetBehavior.from(bottomSheet!!)
        behavior.state = BottomSheetBehavior.STATE_EXPANDED

        dialog.show()

        bindingFilterDrawer.closeButton.setOnClickListener { dialog.dismiss() }
        bindingFilterDrawer.priceRangeSlider.apply {
            valueFrom = 0f
            valueTo = 50000f
            setValues(minPrice.toFloat(), maxPrice.toFloat())

            addOnChangeListener { slider, _, _ ->
                minPrice = slider.values[0].toInt()
                maxPrice = slider.values[1].toInt()
            }
        }
        bindingFilterDrawer.categoryRecyclerView.layoutManager =
            LinearLayoutManager(this, RecyclerView.VERTICAL, false)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.categoryList.collectLatest { categoryList ->
                    if (categoryList == null) {
                        viewModel.getCategory()
                    }
                    categoryList?.data?.let { categories ->
                        bindingFilterDrawer.categoryRecyclerView.adapter =
                            CategoryFilterAdapter2(this@CollectionActivity, viewModel, categories.filter { it.name.isNotEmpty() })
                    }
                }
            }
        }
        bindingFilterDrawer.apply.setOnClickListener {
            val selectedCategoryIds = viewModel.getSelectedCategoryIds()

            Selections.selectedCategoryID2 = selectedCategoryIds

            fetchCollectionProducts(Selections.selectedCollectionID ?: -1)

            dialog.dismiss()
        }


        bindingFilterDrawer.reset.setOnClickListener {
            resetFiltersAndSort()
            dialog.dismiss()
        }
    }
    private fun setSearchView() {
        // Enable search field interaction
        bind.searchET.isEnabled = true
        bind.searchET.isFocusable = true
        bind.searchET.isFocusableInTouchMode = true
        bind.searchET.isCursorVisible = true

        // When clicked, ensure the EditText gets focus and opens the keyboard
        bind.searchET.setOnClickListener {
            bind.searchET.requestFocus()
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(bind.searchET, InputMethodManager.SHOW_IMPLICIT)
        }

        // Listen for text changes with debounce to avoid frequent filtering
        bind.searchET.textChanges().debounce(300)
            .onEach {
                Log.d("SearchDebug", "User typed: $it") // Log the input
                viewModel.searchProduct(it.toString().trim()) // Trigger search function
            }
            .launchIn(lifecycleScope)

        bind.searchET.setOnEditorActionListener { v, actionId, event ->
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH || actionId == android.view.inputmethod.EditorInfo.IME_ACTION_DONE) {
                // Dismiss the keyboard when "Search" or "Done" is pressed
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(v.windowToken, 0)
                true
            } else {
                false
            }
        }

        // Collect the search results and update the RecyclerView
        lifecycleScope.launchWhenStarted {
            viewModel.searchList.collect { searchResults ->
                Log.d("SearchDebug", "Search results: ${searchResults?.size ?: 0} items found") // Log results
                if (!firstTime) {
                    // If there are no results, show "No Products" text
                    if (searchResults.isNullOrEmpty()) {
                        setProductData(emptyList())
                    } else {
                        setProductData(searchResults) // Update the product data in RecyclerView
                    }
                }
                firstTime = false
            }
        }
    }

    private fun setProductData(products: List<ProductListItem>) {
        bind.searchET.isEnabled = true
        bind.txtNoProduct.visibility = if (products.isNullOrEmpty()) View.VISIBLE else View.GONE

        // Bind the filtered products to the RecyclerView
        adapter = ProductAdapter(products, this, lifecycleScope)
        bind.collectionRv.adapter = adapter

        val spanCount = Temp.storeSettings?.data?.product_list_span_mobile ?: 2
        bind.collectionRv.layoutManager = GridLayoutManager(this, spanCount)
        bind.collectionRv.clearItemDecorations()
        bind.collectionRv.addItemDecoration(GridSpacingItemDecoration(spanCount, 24, false))
    }


}
