package com.socialsellers.stepkaro.workers

import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.models.CategoryData


class SubCategoryWorker {

    private val api = ApiInstance.get()

    suspend fun fetchCategoryById(categoryId: Int): CategoryData? {
        return try {
            val response = api.getCategoryById(categoryId) // Call API to fetch full category
            if (response.isSuccessful) {
                response.body()?.data // Return full CategoryData (which includes category name)
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

