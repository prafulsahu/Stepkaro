package com.socialsellers.stepkaro.frags

import androidx.lifecycle.ViewModel
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.socialsellers.stepkaro.models.ProductRandomResponse
import com.socialsellers.stepkaro.models.product.all.ProductListItem
import com.socialsellers.stepkaro.utils.ConstantVariable.LIST_LIMIT_HOME_PRODUCT
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.workers.ProductWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SearchVM : ViewModel() {

    private var _selectedProductData: MutableStateFlow<MutableList<ProductListItem>> =
        MutableStateFlow(mutableListOf())
    val selectedProductData: StateFlow<MutableList<ProductListItem>> = _selectedProductData

    private var _productData: MutableStateFlow<ProductRandomResponse?> = MutableStateFlow(null)
    val productData: StateFlow<ProductRandomResponse?> = _productData

    var _sortOption: MutableStateFlow<String?> = MutableStateFlow(null)
    val sortOption: StateFlow<String?> = _sortOption

    var _minPrice: MutableStateFlow<Double> = MutableStateFlow(0.0)
    val minPrice: StateFlow<Double> = _minPrice

    var _maxPrice: MutableStateFlow<Double> = MutableStateFlow(10000.0)
    val maxPrice: StateFlow<Double> = _maxPrice

    var _selectedCategory: MutableStateFlow<List<Int>> = MutableStateFlow(emptyList())
    val selectedCategory: StateFlow<List<Int>> = _selectedCategory

    fun selectDeselectProduct(product: ProductListItem) {
        if (_selectedProductData.value.contains(product)) {
            _selectedProductData.value.remove(product)
        } else {
            _selectedProductData.value.add(product)
        }
    }

    suspend fun getProductListing(key: String?, pageNo: Int, swiperSearch: SwipeRefreshLayout) {
        val data = ProductWorker().searchMap(getQueryMap(key, pageNo), swiperSearch)
        _productData.value = null
        _productData.value = data
    }

    private fun getQueryMap(key: String?, pageNo: Int): Map<String, String> {
        val queryMap = hashMapOf<String, String>()
        queryMap["pagination[page]"] = pageNo.toString()
        queryMap["pagination[pageSize]"] = LIST_LIMIT_HOME_PRODUCT.toString()
        if (selectedCategory.value.isNotEmpty())
            queryMap["category"] = selectedCategory.value.toString()
        queryMap["qs"] = key ?: ""
        queryMap["price[min]"] = minPrice.value.toString()
        queryMap["price[max]"] = maxPrice.value.toString()

        when (sortOption.value) {
            null -> {
            }

            MyUtils.SortOptions.newest -> {
                queryMap["orderBy[date]"] = MyUtils.SortOptions.newest
            }

            MyUtils.SortOptions.oldest -> {
                queryMap["orderBy[date]"] = MyUtils.SortOptions.oldest
            }

            MyUtils.SortOptions.priceL2H -> {
                queryMap["orderBy[price]"] = MyUtils.SortOptions.priceL2H
            }

            MyUtils.SortOptions.priceH2L -> {
                queryMap["orderBy[price]"] = MyUtils.SortOptions.priceH2L
            }
        }
        return queryMap
    }

}