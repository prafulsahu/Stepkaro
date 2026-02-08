package com.socialsellers.stepkaro.workers

import android.util.Log
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.models.ProductDescriptionData
import com.socialsellers.stepkaro.models.ProductDescriptionRequest
import com.socialsellers.stepkaro.models.ProductRandomResponse
import com.socialsellers.stepkaro.models.SelectedProductsRequest
import com.socialsellers.stepkaro.models.SelectedProductsVariantRequest
import com.socialsellers.stepkaro.models.product.all.ProductListItem
import com.socialsellers.stepkaro.models.product.one.ProductOneResponse
import com.socialsellers.stepkaro.models.product.one.review.ReviewList
import com.socialsellers.stepkaro.models.product.selected.listing.SelectedProductData

class ProductWorker {

    val api = ApiInstance.get()

    suspend fun getAll(
        token: String,
        query: Map<String, String>,
    ): List<ProductListItem>? {
        val call = api.getProducts(
            token, query
        )

        if (call.isSuccessful) {
            if (call.code() == 200) {
                return call.body()?.data
            }
        }
        return null
    }
    suspend fun getSellingProducts(): List<com.socialsellers.stepkaro.models.product.all.ProductListItem>? {
        val response = api.getProductSellingDetails(8) // Fetch all selling products (replace 8 with dynamic ID if needed)
        return if (response.isSuccessful) {
            val productResponse = response.body() // ✅ This now returns `ProductResponse`
            val productList = productResponse?.data // ✅ Extract `data` field

            Log.d("API_SUCCESS", "Extracted Product List: ${productList?.size}, Data: $productList")

            productList // ✅ Return actual product list
        } else {
            Log.e("API_ERROR", "Failed: ${response.errorBody()?.string()}") // Log errors
            null
        }
    }






    suspend fun getRandom(token: String): List<ProductListItem>? {

        val call = api.getRandomProducts(token = token)

        if (call.isSuccessful) {
            if (call.code() == 200) {
                return call.body()?.data
            }
        }
        return null
    }

    /* suspend fun search(key: String): ProductList? {

         val call = api.searchProducts(key)

         if (call.isSuccessful) {
             if (call.code() == 200) {
                 return call.body()
             }
         }
         return null
     }*/

    suspend fun searchMap(
        query: Map<String, String>, swiperSearch: SwipeRefreshLayout? = null
    ): ProductRandomResponse? {
        val call = api.searchProductsMap(query)
        if (call.isSuccessful) {
            if (call.code() == 200) {
                return call.body()
            }
        } else {
            swiperSearch?.isRefreshing = false
        }
        return null
    }

    suspend fun filterSort(
        query: Map<String, String>, swiperSearch: SwipeRefreshLayout? = null
    ): ProductRandomResponse? {
        val call = api.sortFilterProducts(query)
        if (call.isSuccessful) {
            if (call.code() == 200) {
                return call.body()
            }
        } else {
            swiperSearch?.isRefreshing = false
        }
        return null
    }

    suspend fun filterMap(
        query: Map<String, String>, swiperSearch: SwipeRefreshLayout? = null
    ): ProductRandomResponse? {
        val call = api.filterProductsMap(query)
        if (call.isSuccessful) {
            if (call.code() == 200) {
                return call.body()
            }
        } else {
            swiperSearch?.isRefreshing = false
        }
        return null
    }

    suspend fun getOne(id: Int, token: String): ProductOneResponse? {
        val call = api.getOneProductCustom(id, token)

        if (call.isSuccessful) {
            if (call.code() == 200) {
                return call.body()
            }
        }
        return null
    }

    suspend fun getSelected(ids: List<Int>): List<ProductListItem>? {
        val data = SelectedProductsRequest(products = ids)
        val call = api.getSelectedProduct(data)


        if (call.isSuccessful) {
            if (call.code() == 200) {
                return call.body()?.data
            }
        }
        return null
    }

    suspend fun getSelectedVariants(ids: List<Int>): List<SelectedProductData>? {

        val call = api.getSelectedProductVariant(SelectedProductsVariantRequest(ids))
        Log.d("Selected product", "getSelected: ${call.body()}")
        Log.d("Selected product", "getSelected: ${call}")
        if (call.isSuccessful) {
            if (call.code() == 200) {
                return call.body()?.data
            }
        }
        return null
    }

    suspend fun getProductDescription(id: Int): String? =
        getProductDescription(listOf(id))?.get(0)?.desc

    private suspend fun getProductDescription(id: List<Int>): List<ProductDescriptionData>? {
        val call = api.getProductDescription(ProductDescriptionRequest(id.map { it.toString() }))
        val data = call.body()?.data
        if (call.isSuccessful && data != null) {
            if (call.code() == 200) {
                return data
            }
        }
        return null
    }

    suspend fun getProductReview(pid: Int, userToken: String): ReviewList? {
        val call = api.getProductReviews(pid, token = userToken)
        if (call.isSuccessful && call.body() != null) {
            if (call.code() == 200) {
                return call.body()
            }
        }
        return null
    }
}