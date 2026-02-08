package com.socialsellers.stepkaro.activity.globals

import androidx.lifecycle.ViewModel
import com.socialsellers.stepkaro.models.category.list.Category
import com.socialsellers.stepkaro.models.category.list.CategoryList
import com.socialsellers.stepkaro.workers.CategoryWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class CategoryAllVM : ViewModel() {

    private var _categoryList: MutableStateFlow<CategoryList?> = MutableStateFlow(null)
    val categoryList: StateFlow<CategoryList?> = _categoryList
    suspend fun getCategories() {
        _categoryList.value = CategoryWorker().getAll(0)
    }

    private var _searchList: MutableStateFlow<List<Category>?> = MutableStateFlow(null)
    val searchList: StateFlow<List<Category>?> = _searchList

    fun searchCategory(key: String) {
        val result = _categoryList.value?.data?.filter { it.name.contains(key, ignoreCase = true) }
        _searchList.value = result
    }

}