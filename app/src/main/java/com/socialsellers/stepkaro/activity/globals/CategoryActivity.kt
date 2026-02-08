package com.socialsellers.stepkaro.activity.globals

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.ShareProductsFragment2
import com.socialsellers.stepkaro.Temp
import com.socialsellers.stepkaro.activity.ProductActivity
import com.socialsellers.stepkaro.adapters.category.SubCategoryAdapter
import com.socialsellers.stepkaro.adapters.product.ProductAdapter
import com.socialsellers.stepkaro.databinding.ActivityCategoryBinding
import com.socialsellers.stepkaro.models.Category
import com.socialsellers.stepkaro.models.SubCategory
import com.socialsellers.stepkaro.models.product.all.ProductListItem
import com.socialsellers.stepkaro.utils.GridSpacingItemDecoration
import com.socialsellers.stepkaro.utils.HorizontalSpaceItemDecoration
import com.socialsellers.stepkaro.utils.MyUtils.clearItemDecorations
import com.socialsellers.stepkaro.utils.MyUtils.hide
import com.socialsellers.stepkaro.utils.MyUtils.show
import com.socialsellers.stepkaro.utils.textChanges
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class CategoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCategoryBinding
    private lateinit var viewModel: CategoryVM
    private lateinit var swiper: SwipeRefreshLayout
    private lateinit var subCategoryRv: RecyclerView
    private lateinit var productRv: RecyclerView
    private var firstTime = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityCategoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.hide()
        val categoryId = intent.getIntExtra("category_id", -1)

        viewModel = ViewModelProvider(this)[CategoryVM::class.java]
        swiper = binding.swiperCategoryProducts
        subCategoryRv = binding.subCategoryRv
        productRv = binding.categoryProductRv

        productRv.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!isAtTop()) {
                    binding.searchL.hide()
                }
            }

            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    if (isAtTop()) {
                        binding.searchL.show()
                    }
                }
            }

            private fun isAtTop(): Boolean {
                val firstVisibleItemPosition =
                    (binding.categoryProductRv.layoutManager as GridLayoutManager).findFirstVisibleItemPosition()
                val spanCount = Temp.storeSettings?.data?.product_list_span_mobile ?: 3
                return firstVisibleItemPosition <= (spanCount * 2)
            }
        })

        swiper.setOnRefreshListener {
            swiper.isRefreshing = false
        }
        binding.backbtn.setOnClickListener { finish() }
        setSearchView()

        lifecycleScope.launch {
            viewModel.getOneCategoryPopulated(categoryId)
        }


        lifecycleScope.launch {
            viewModel.categoryOneFullData.collect { categoryData ->
                if (categoryData != null) {
                    binding.categoryName.text = categoryData.name

                    if (!categoryData.products.isNullOrEmpty()) {
                        setProductData(categoryData.products)
                    } else {
                        binding.txtNoProduct.visibility = View.VISIBLE
                    }

                    // Set Sub Categories to RecyclerView
                    if (!categoryData.sub_categories.isNullOrEmpty()) {
                        val newSubCategories = categoryData.sub_categories.toMutableList()
                        newSubCategories.add(0, SubCategory(0, "All", null, "", "", Category(0, "All")))

                        subCategoryRv.apply {
                            adapter = SubCategoryAdapter(newSubCategories, this@CategoryActivity)
                            layoutManager = LinearLayoutManager(this@CategoryActivity, LinearLayoutManager.HORIZONTAL, false)
                            clearItemDecorations()
                            addItemDecoration(
                                HorizontalSpaceItemDecoration(
                                    resources.getDimensionPixelSize(R.dimen.home_horizontal_padding_half),
                                    resources.getDimensionPixelSize(R.dimen.home_horizontal_padding)
                                )
                            )
                        }
                    }
                    swiper.isRefreshing = false
                }
            }
        }
    }

    private fun setSearchView() {
        binding.searchET.isEnabled = false
        binding.searchET.textChanges().debounce(300)
            .onEach { viewModel.searchProduct(it.toString().trim()) }
            .launchIn(lifecycleScope)

        lifecycleScope.launchWhenStarted {
            viewModel.searchList.collect {
                if (!firstTime) {
                    if (it.isNullOrEmpty())
                        setProductData(emptyList())
                    else
                        setProductData(it)
                }
                firstTime = false
            }
        }
    }

    private fun setProductData(products: List<ProductListItem>) {
        binding.searchET.isEnabled = true
        binding.txtNoProduct.visibility = if (products.isNullOrEmpty()) View.VISIBLE else View.GONE

        val adapter = ProductAdapter(products, this, lifecycleScope)
        productRv.adapter = adapter
        val spanCount = Temp.storeSettings?.data?.product_list_span_mobile ?: 2
        productRv.layoutManager = GridLayoutManager(this, spanCount)
        productRv.clearItemDecorations()
        productRv.addItemDecoration(GridSpacingItemDecoration(spanCount, 24, false))

        val fragment = ShareProductsFragment2(adapter)
        supportFragmentManager.beginTransaction()
            .replace(R.id.shareFragment, fragment)
            .commit()
    }

    private fun openProductActivity(subCategoryId: Int) {
        val intent = Intent(this, ProductActivity::class.java)
        intent.putExtra("sub_category_id", subCategoryId)
        startActivity(intent)
    }
}
