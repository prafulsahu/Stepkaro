package com.socialsellers.stepkaro.activity

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.adapters.product.ProductAdapter
import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.databinding.ActivityProductBinding
import com.socialsellers.stepkaro.databinding.DrawerFilterBinding
import com.socialsellers.stepkaro.databinding.DrawerSortBinding
import com.socialsellers.stepkaro.models.SubCategoryProductResponse
import com.socialsellers.stepkaro.models.product.all.ProductListItem
import com.socialsellers.stepkaro.utils.GridSpacingItemDecoration
import com.socialsellers.stepkaro.utils.MyUtils.setNewChecked
import com.socialsellers.stepkaro.utils.textChanges
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class ProductActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductBinding
    private lateinit var adapter: ProductAdapter
    private var allProducts: List<ProductListItem> = emptyList() // Store all products

    private var minPrice: Int = 0
    private var maxPrice: Int = 50000
    private var selectedSort: String = ""

    private val searchQuery = MutableStateFlow("") // Holds search query state
    private val dateFormatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val subCategoryId = intent.getIntExtra("sub_category_id", -1)

        setupRecyclerView()
        setupSearchView() // Initialize search functionality

        if (subCategoryId != -1) {
            fetchProducts(subCategoryId)
        } else {
            Toast.makeText(this, "Invalid Subcategory", Toast.LENGTH_SHORT).show()
            finish()
        }

        binding.sortLayout.setOnClickListener { showSortDrawer() }
        binding.filterLayout.setOnClickListener { showFilterDrawer() }
        binding.backbtn.setOnClickListener { finish() }

        // Observe search changes and update UI
        lifecycleScope.launch {
            searchQuery.debounce(300).collectLatest { query ->
                filterAndDisplayProducts(query)
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = ProductAdapter(emptyList(), this, lifecycleScope)
        binding.recyclerView.layoutManager = GridLayoutManager(this, 2)
        binding.recyclerView.addItemDecoration(
            GridSpacingItemDecoration(2, resources.getDimensionPixelSize(R.dimen.recycler_item_spacing), true)
        )
        binding.recyclerView.adapter = adapter
    }

    private fun setupSearchView() {
        binding.searchET.textChanges().debounce(300)
            .onEach { searchQuery.value = it.toString().trim() }
            .launchIn(lifecycleScope)
    }

    private fun fetchProducts(subCategoryId: Int) {
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val response = ApiInstance.get().getProductsBySubCategory(subCategoryId)
                if (response.isSuccessful) {
                    val productResponse: SubCategoryProductResponse? = response.body()
                    allProducts = productResponse?.data?.Product ?: emptyList()

                    filterAndDisplayProducts(searchQuery.value) // Filter and show products

                    binding.categoryName.text = productResponse?.data?.Sub_category?.name ?: "Unknown Subcategory"
                } else {
                    Toast.makeText(this@ProductActivity, "Failed to fetch products", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@ProductActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun filterAndDisplayProducts(query: String) {
        var filteredProducts = allProducts.filter { it.name.contains(query, ignoreCase = true) }

        // Apply price filter
        filteredProducts = filteredProducts.filter { product ->
            val price: Int = product.variants?.firstOrNull()?.price?.toInt() ?: Int.MAX_VALUE
            price in minPrice..maxPrice
        }

        // Apply sorting
        filteredProducts = when (selectedSort) {
            "newest" -> filteredProducts.sortedByDescending {
                try { dateFormatter.parse(it.createdAt)?.time ?: 0L } catch (e: Exception) { 0L }
            }
            "low_to_high" -> filteredProducts.sortedBy { it.variants?.firstOrNull()?.price?.toInt() ?: Int.MAX_VALUE }
            "high_to_low" -> filteredProducts.sortedByDescending { it.variants?.firstOrNull()?.price?.toInt() ?: Int.MIN_VALUE }
            else -> filteredProducts
        }

        // Update UI
        adapter = ProductAdapter(filteredProducts, this, lifecycleScope)
        binding.recyclerView.adapter = adapter
        binding.recyclerView.visibility = if (filteredProducts.isNotEmpty()) View.VISIBLE else View.GONE
        binding.noDataText.visibility = if (filteredProducts.isEmpty()) View.VISIBLE else View.GONE
    }
    private fun showSortDrawer() {
        BottomSheetDialog(this).apply {
            val bindingSortDrawer = DrawerSortBinding.inflate(layoutInflater)
            setContentView(bindingSortDrawer.root)

            show()

            bindingSortDrawer.closeButton.setOnClickListener { dismiss() }
            bindingSortDrawer.defaultSortLayout.setOnClickListener {
                bindingSortDrawer.sortGroup.setNewChecked(context, bindingSortDrawer.defaultSort.id)
                selectedSort = "default"
            }
            bindingSortDrawer.newestLayout.setOnClickListener {
                bindingSortDrawer.sortGroup.setNewChecked(context, bindingSortDrawer.newest.id)
                selectedSort = "newest"
            }
            bindingSortDrawer.low2HighLayout.setOnClickListener {
                bindingSortDrawer.sortGroup.setNewChecked(context, bindingSortDrawer.low2High.id)
                selectedSort = "low_to_high"
            }
            bindingSortDrawer.high2LowLayout.setOnClickListener {
                bindingSortDrawer.sortGroup.setNewChecked(context, bindingSortDrawer.high2Low.id)
                selectedSort = "high_to_low"
            }
            bindingSortDrawer.apply.setOnClickListener {
                fetchProducts(intent.getIntExtra("sub_category_id", -1))
                dismiss()
            }
            bindingSortDrawer.reset.setOnClickListener {
                selectedSort = ""
                fetchProducts(intent.getIntExtra("sub_category_id", -1))
                dismiss()
            }
        }
    }

    private fun showFilterDrawer() {
        val dialog = BottomSheetDialog(this)
        val bindingFilterDrawer = DrawerFilterBinding.inflate(layoutInflater)

        dialog.setContentView(bindingFilterDrawer.root)

        // Ensure full height
        bindingFilterDrawer.root.layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT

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

        bindingFilterDrawer.apply.setOnClickListener {
            fetchProducts(intent.getIntExtra("sub_category_id", -1))
            dialog.dismiss()
        }
        bindingFilterDrawer.reset.setOnClickListener {
            minPrice = 0
            maxPrice = 50000
            fetchProducts(intent.getIntExtra("sub_category_id", -1))
            dialog.dismiss()
        }
    }

}



