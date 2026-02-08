package com.socialsellers.stepkaro.activity.globals

import androidx.lifecycle.ViewModel
import com.socialsellers.stepkaro.models.product.one.ProductOneResponse
import com.socialsellers.stepkaro.models.variant.one.VariantInfoOneResponse
import com.socialsellers.stepkaro.workers.ProductWorker
import com.socialsellers.stepkaro.workers.VariantWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AddToCartVM : ViewModel() {

    private var _productInfo: MutableStateFlow<ProductOneResponse?> = MutableStateFlow(null)
    val productInfo: StateFlow<ProductOneResponse?> = _productInfo

    private var _variantInfo: MutableStateFlow<VariantInfoOneResponse?> = MutableStateFlow(null)
    val variantInfo: StateFlow<VariantInfoOneResponse?> = _variantInfo

    private var _quantity: MutableStateFlow<Int> = MutableStateFlow(1)
    val quantity: StateFlow<Int> = _quantity

    var isFirstTime = true

    suspend fun getProductInfo(pid: Int, token: String) {
        _productInfo.value = ProductWorker().getOne(pid, token)
    }

    suspend fun getVariantInfo(vid: Int) {
        _variantInfo.value = VariantWorker().getOneVariantInfo(vid)
        val quantityV = _variantInfo.value?.quantity ?: 1
        if (quantity.value > quantityV) {
            _quantity.value = quantityV
        }

        if (isFirstTime) {
            setQTY(1)
            isFirstTime = false
        }

    }

    fun setQTY(qty: Int): String? {
        val maxQty = _variantInfo.value?.quantity ?: 1
        if (qty > maxQty) {
            _quantity.value = maxQty
            return "Can not add more quantity than the available stock."
        }

        if (qty == 0) {
            _quantity.value = 1
            return "Quantity can not be Zero. Minimum is 1"
        }

        _quantity.value = qty
        return null
    }


}