package com.socialsellers.stepkaro.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialsellers.stepkaro.models.UserInfoStore
import com.socialsellers.stepkaro.models.address.get.AddressGetResponse
import com.socialsellers.stepkaro.models.global.GlobalResponse
import com.socialsellers.stepkaro.models.variant.one.VariantInfoOneResponse
import com.socialsellers.stepkaro.workers.AddressWorker
import com.socialsellers.stepkaro.workers.GlobalWorker
import com.socialsellers.stepkaro.workers.VariantWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class QuickOrderVM : ViewModel() {

    private var _addressList: MutableStateFlow<AddressGetResponse?> = MutableStateFlow(null)
    val addressList: StateFlow<AddressGetResponse?> = _addressList

    private var _variantInfo: MutableStateFlow<VariantInfoOneResponse?> = MutableStateFlow(null)
    val variantInfo: StateFlow<VariantInfoOneResponse?> = _variantInfo

    private var _globalInfo: MutableStateFlow<GlobalResponse?> = MutableStateFlow(null)
    val globalInfo: StateFlow<GlobalResponse?> = _globalInfo

    private var _quantity: MutableStateFlow<Int> = MutableStateFlow(0)
    val quantity: StateFlow<Int> = _quantity

    private var _subTotal: MutableStateFlow<Double> = MutableStateFlow(0.0)
    val subTotal: StateFlow<Double> = _subTotal

    private var _totalSum: MutableStateFlow<Double> = MutableStateFlow(0.0)
    val totalSum: StateFlow<Double> = _totalSum

    private var _isCOD: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isCOD: StateFlow<Boolean> = _isCOD

    fun getAddressList(token: String, userInfo: UserInfoStore) {
        viewModelScope.launch {
            _addressList.value = AddressWorker(token).getAddressList(userInfo.id!!)
        }
    }

    fun getVariantInfo(vID: Int) {
        viewModelScope.launch {
            _variantInfo.value = VariantWorker().getOneVariantInfo(vID)
        }
    }

    fun getGlobalInfo(token: String) {
        viewModelScope.launch {
            _globalInfo.value = GlobalWorker(token).getGlobalData()
        }
    }

    fun incQty() {
        setQty(_quantity.value + 1)
    }

    fun decQty() {
        setQty(_quantity.value - 1)
    }

    fun setQty(qty: Int) {
        _quantity.value = qty
    }

    fun setSubTotal(price: Double) {
        _subTotal.value = price

        val sum = if (isCOD.value) {
            subTotal.value +
                    (globalInfo.value?.data?.shippingPrice ?: 0.0) +
                    (globalInfo.value?.data?.cod_prepaid ?: 0.0)
        } else {
            subTotal.value + (globalInfo.value?.data?.shippingPrice ?: 0.0)
        }
        setTotalSum(sum)
    }

    private fun setTotalSum(price: Double) {
        _totalSum.value = price
    }

    fun setCOD(status: Boolean) {
        _isCOD.value = status
        val sum = if (isCOD.value) {
            subTotal.value + (globalInfo.value?.data?.shippingPrice?:0.0) + (globalInfo.value?.data?.cod_prepaid?:0.0)
        } else {
            subTotal.value + (globalInfo.value?.data?.shippingPrice?:0.0)
        }
        setTotalSum(sum)
    }


}