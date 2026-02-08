package com.socialsellers.stepkaro.activity.cart

import android.util.Log
import androidx.lifecycle.ViewModel
import com.socialsellers.stepkaro.Constants
import com.socialsellers.stepkaro.models.global.GlobalResponse
import com.socialsellers.stepkaro.models.product.one.coupon.AppliedCoupon
import com.socialsellers.stepkaro.models.product.selected.listing.SelectedProductData
import com.socialsellers.stepkaro.workers.GlobalWorker
import com.socialsellers.stepkaro.workers.ProductWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CartVM : ViewModel() {

    private var _totalAppliedCoupon: MutableStateFlow<MutableList<AppliedCoupon>> =
        MutableStateFlow(
            mutableListOf()
        )
    val totalAppliedCoupon: StateFlow<List<AppliedCoupon>> = _totalAppliedCoupon

    fun addCoupon(coupon: AppliedCoupon) {
        val iterator = _totalAppliedCoupon.value.iterator()
        while (iterator.hasNext()) {
            val item = iterator.next()
            if (item.variantId == coupon.variantId) {
                iterator.remove() // Safe removal using Iterator
            }
        }
        _totalAppliedCoupon.value.add(coupon) // Safely add new coupon after removals
    }

    fun removeCoupon(coupon: AppliedCoupon) {
        val iterator = _totalAppliedCoupon.value.iterator()
        while (iterator.hasNext()) {
            val item = iterator.next()
            if (item.variantId == coupon.variantId) {
                iterator.remove() // Safe removal using Iterator
            }
        }
    }

    fun clearCoupon() {
        _totalAppliedCoupon.value = mutableListOf()
    }

    private var _cartVariantInfo: MutableStateFlow<List<SelectedProductData>?> =
        MutableStateFlow(null)
    val cartVariantInfo: StateFlow<List<SelectedProductData>?> = _cartVariantInfo

    private var _modeOfPayment: MutableStateFlow<Constants.MODE_OF_PAYMENT?> =
        MutableStateFlow(Constants.MODE_OF_PAYMENT.PREPAID)
    val modeOfPayment: StateFlow<Constants.MODE_OF_PAYMENT?> = _modeOfPayment

    private var _globalData: MutableStateFlow<GlobalResponse?> = MutableStateFlow(null)
    val globalData: StateFlow<GlobalResponse?> = _globalData

    private var _refreshCart: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val refreshCart: StateFlow<Boolean> = _refreshCart

    fun makeVariantEmpty() {
        _cartVariantInfo.value = null
    }

    fun setModeOfPayment(mode: Constants.MODE_OF_PAYMENT?) {
        _modeOfPayment.value = mode
    }

    suspend fun getGlobalData(token: String) {
        _globalData.value = GlobalWorker(token).getGlobalData()
    }

    suspend fun getCartVariantInfo(ids: List<Int>) {
        _cartVariantInfo.value = ProductWorker().getSelectedVariants(ids)
    }

    fun setRefresh(toggle: Boolean) {
        _refreshCart.value = toggle
    }
    private val _uploadedImageId = MutableStateFlow(0)
    val uploadedImageId = _uploadedImageId.asStateFlow()

    fun setImageUploadId(state: Int) {
        Log.d("Selected Address activity", "setImageUploadId1: $state")
        _uploadedImageId.value = state
    }
  private val _uploadedImageDocumentId = MutableStateFlow(0)
    val uploadedImageDocumentId = _uploadedImageDocumentId.asStateFlow()

    fun setImageUploadDocumentId(state: Int) {
        Log.d("Selected Address activity", "setImageUploadId2: $state")
        _uploadedImageDocumentId.value = state
    }

}

/* private var _subTotal: MutableStateFlow<Double> = MutableStateFlow(0.0)
   val subTotal: StateFlow<Double> = _subTotal

   private var _totalSum: MutableStateFlow<Double> = MutableStateFlow(0.0)
   val totalSum: StateFlow<Double> = _totalSum

   private var _totalMargin: MutableStateFlow<Double> = MutableStateFlow(0.0)
   val totalMargin: StateFlow<Double> = _totalMargin

   private var _isCOD: MutableStateFlow<Boolean> = MutableStateFlow(false)
   val isCOD: StateFlow<Boolean> = _isCOD*/

/* fun setSubTotal(sum:Double):Boolean{
     return try {
         _subTotal.value = sum
         true
     }catch (ex:Exception){
         ex.printStackTrace()
         false
     }
 }

 fun setTotalSum(sum:Double):Boolean{
     return try {
         _totalSum.value = sum
         true
     }catch (ex:Exception){
         ex.printStackTrace()
         false
     }
 }

 fun setTotalMargin(sum:Double):Boolean{
     return try {
         _totalMargin.value = sum
         true
     }catch (ex:Exception){
         ex.printStackTrace()
         false
     }
 }

 fun setCOD(state:Boolean){
     _isCOD.value = state
 }*/