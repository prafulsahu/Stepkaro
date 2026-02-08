package com.socialsellers.stepkaro.activity.globals

import android.util.Log
import androidx.lifecycle.ViewModel
import com.socialsellers.stepkaro.models.category.fullData.CategoryFullInfo
import com.socialsellers.stepkaro.models.product.all.ProductListItem
import com.socialsellers.stepkaro.workers.CategoryWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class CategoryVM : ViewModel() {

    private var _categoryOneFullData: MutableStateFlow<CategoryFullInfo?> = MutableStateFlow(null)
    val categoryOneFullData: StateFlow<CategoryFullInfo?> = _categoryOneFullData
    suspend fun getOneCategoryPopulated(categoryId: Int) {
        Log.d("CategoryVM", "Fetching data for categoryId: $categoryId")

        val categoryDataProducts = CategoryWorker().getProducts(categoryId.toString()) // Convert to String
        if (categoryDataProducts != null) {
            _categoryOneFullData.value = _categoryOneFullData.value
                ?.copy(products = categoryDataProducts.Product)
                ?: CategoryFullInfo(
                    categoryDataProducts.category.id, categoryDataProducts.category.name,
                    categoryDataProducts.Product, emptyList(), "", categoryDataProducts.category.thumbnail
                )
        } else {
            _categoryOneFullData.value = null
        }

        val categoryDataSubCategory = CategoryWorker().getSubcategory(categoryId.toString()) // Convert to String
        Log.d("CategoryVM", "Fetched Subcategories: $categoryDataSubCategory")

        if (categoryDataSubCategory != null) {
            _categoryOneFullData.value = _categoryOneFullData.value
                ?.copy(sub_categories = categoryDataSubCategory)
        } else {
            _categoryOneFullData.value = null
        }
    }


    private var _searchList: MutableStateFlow<List<ProductListItem>?> = MutableStateFlow(null)
    val searchList: StateFlow<List<ProductListItem>?> = _searchList

    fun searchProduct(key: String) {
        val result = _categoryOneFullData.value?.products?.filter {
            it.name.contains(key, ignoreCase = true)
        }
        _searchList.value = result
    }

    fun searchProduct_subCategory(sub_category_id: Int) {
        val result = _categoryOneFullData.value?.products?.filter {
            it.sub_category_ssa == sub_category_id
        }
        _searchList.value = result
    }


}