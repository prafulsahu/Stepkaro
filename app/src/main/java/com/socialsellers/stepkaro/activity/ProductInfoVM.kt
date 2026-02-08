package com.socialsellers.stepkaro.activity

import androidx.lifecycle.ViewModel
import com.socialsellers.stepkaro.models.product.one.ProductOneResponse
import com.socialsellers.stepkaro.models.product.one.review.ReviewList
import com.socialsellers.stepkaro.workers.ProductWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ProductInfoVM : ViewModel() {

    private var _productInfo: MutableStateFlow<ProductOneResponse?> = MutableStateFlow(null)
    val productInfo: StateFlow<ProductOneResponse?> = _productInfo

    private var _reviewList: MutableStateFlow<ReviewList?> = MutableStateFlow(null)
    val reviewList: StateFlow<ReviewList?> = _reviewList

    suspend fun getProductInfo(pid: Int, token: String) {
        _productInfo.value = ProductWorker().getOne(pid, token)
    }

    suspend fun getProductReview(pid: Int, userToken: String) {
        _reviewList.value = ProductWorker().getProductReview(pid,userToken)
    }

}