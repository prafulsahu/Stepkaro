package com.socialsellers.stepkaro.workers

import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.models.SubCategory
import com.socialsellers.stepkaro.models.category.CategoryData
import com.socialsellers.stepkaro.models.category.list.CategoryList

class CategoryWorker {

    val api = ApiInstance.get()

    suspend fun getAll(addViewAll: Int = 1): CategoryList? {
        val call = api.getCategories()
        if (call.isSuccessful) {
            if (call.code() == 200) {
                if (addViewAll == 0)
                    return call.body()
                else {
                    val data = call.body()
//                    data?.data?.add(0, Category("", 0, "View All", "", null, ""))
                    return call.body()
                }
            }
        }
        return null
    }

    suspend fun getProducts(id: String): CategoryData? {

        val call = api.getCategoryProducts(id)
        val res = call.body()?.data
        if (call.isSuccessful) {
            if (call.code() == 200 && res != null) {
                return res
            }
        }
        return null
    }

    suspend fun getSubcategory(id: String): List<SubCategory>? {
        val call = api.getSubCategoryCategory(id)
        val res = call.body()?.data
        if (call.isSuccessful) {
            if (call.code() == 200 && res != null) {
                return res
            }
        }
        return null
    }

}