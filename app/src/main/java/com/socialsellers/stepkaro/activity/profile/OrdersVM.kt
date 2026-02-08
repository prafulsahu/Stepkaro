package com.socialsellers.stepkaro.activity.profile

import android.content.Context
import android.util.Log
import android.widget.LinearLayout
import androidx.lifecycle.ViewModel
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.socialsellers.stepkaro.models.MyEnquiresListModal
import com.socialsellers.stepkaro.models.ReturnRequestListModal
import com.socialsellers.stepkaro.models.order.listing.UploadImagesModal
import com.socialsellers.stepkaro.models.order.listing.newOrderRes.OrderListingResponseNew
import com.socialsellers.stepkaro.models.order.single.SingleOrderRes
import com.socialsellers.stepkaro.models.order.single.SingleOrderResponse
import com.socialsellers.stepkaro.utils.ConstantVariable
import com.socialsellers.stepkaro.utils.MyLoader
import com.socialsellers.stepkaro.utils.api_call_helper.ApiState
import com.socialsellers.stepkaro.workers.OrderWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody

class OrdersVM : ViewModel() {

    private var _tag: MutableStateFlow<com.socialsellers.stepkaro.Constants.ORDER_TYPE?> =
        MutableStateFlow(null)
    val tag: StateFlow<com.socialsellers.stepkaro.Constants.ORDER_TYPE?> = _tag

    private var _orderList: MutableStateFlow<OrderListingResponseNew?> = MutableStateFlow(null)
    val orderList: StateFlow<OrderListingResponseNew?> = _orderList

    private var _orderDetails: MutableStateFlow<SingleOrderRes?> = MutableStateFlow(null)
    val orderDetails: StateFlow<SingleOrderRes?> = _orderDetails //SingleOrderResponse

    private var _imagesData: MutableStateFlow<List<UploadImagesModal>?> = MutableStateFlow(null)
    val imagesData: StateFlow<List<UploadImagesModal>?> = _imagesData

    private var _returnRequestData: MutableStateFlow<JsonElement?> = MutableStateFlow(null)
    val returnRequestData: StateFlow<JsonElement?> = _returnRequestData

    private var _cancelOrderState: MutableStateFlow<Boolean?> = MutableStateFlow(null)
    val cancelOrderState: StateFlow<Boolean?> = _cancelOrderState

    private var _storeUsers: MutableStateFlow<OrderListingResponseNew?> = MutableStateFlow(null)
    val storeUsers: StateFlow<OrderListingResponseNew?> = _storeUsers

    suspend fun cancelOrderVariant(token: String, orderId: Int) {
        _cancelOrderState.value = OrderWorker().cancelOrderVariant(token, orderId)
    }

    suspend fun getOrder(token: String, tag: String, pageNo: Int, loader: MyLoader) {
        loader.show("Please Wait")
        _orderList.value = null
        _orderList.value = OrderWorker().listOrder(token, getQueryMap(tag, pageNo))
        Log.d("OrdersVM", "getOrder: ${_orderList.value}")
        loader.dismiss()
    }

    suspend fun getStoreUsers(token: String, page: Int, pageSize: Int) {
        _storeUsers.value = null // optional: clear previous data or show loading state if needed
        _storeUsers.value = OrderWorker().getStoreUsers(token, page, pageSize)
        Log.d("OrdersVM", "StoreUser: ${_storeUsers.value}")
    }

    private var _invoice: MutableStateFlow<ApiState<ResponseBody>> =
        MutableStateFlow(ApiState.Loading())
    val invoice: StateFlow<ApiState<ResponseBody>> = _invoice


    suspend fun getInvoice(token: String, orderId: String) {
        _invoice.value = ApiState.Loading()
        _invoice.value = OrderWorker().getInvoice(token, orderId)
    }

//    suspend fun getOrderDetails(token: String, orderId: String) {
//        _orderDetails.value = OrderWorker().orderDetails(token, orderId)
//    }

    private var _orderInfo: MutableStateFlow<SingleOrderResponse?> = MutableStateFlow(null)
    val orderInfo: StateFlow<SingleOrderResponse?> = _orderInfo //SingleOrderResponse
    suspend fun getOrderDetails(token: String, orderId: String) {
    _orderInfo.value = OrderWorker().orderDetails(token, orderId)
    }

    suspend fun uploadImages(
        mContext: Context,
        loader: MyLoader,
        token: String,
        imagesData: Array<MultipartBody.Part?>
    ) {
        _imagesData.value = OrderWorker().uploadImages(mContext, loader, token, imagesData)
    }

    suspend fun uploadReviewImages(
        mContext: Context,
        token: String,
        imagesData: RequestBody
    ) {
        _imagesData.value = OrderWorker().uploadReviewImages(mContext, token, imagesData)
    }

    suspend fun returnRequest(
        mContext: Context,
        loader: MyLoader,
        token: String,
        orderID: String,
        data: JsonObject
    ) {
        _returnRequestData.value =
            OrderWorker().returnRequest(mContext, loader, token, orderID, data)
    }

    fun setTag(newTag: com.socialsellers.stepkaro.Constants.ORDER_TYPE?) {
        _tag.value = newTag
    }

    private fun getQueryMap(tag: String, pageNo: Int): Map<String, String> {
        val queryMap = hashMapOf<String, String>()
        queryMap["store"] = "true"
        queryMap["pagination[page]"] = pageNo.toString()
        queryMap["pagination[size]"] = ConstantVariable.LIST_LIMIT_30.toString()
        queryMap["status"] = tag.uppercase()
        return queryMap
    }

    private var _returnRequestListData: MutableStateFlow<List<ReturnRequestListModal>?> =
        MutableStateFlow(null)
    val returnRequestListData: StateFlow<List<ReturnRequestListModal>?> = _returnRequestListData
    suspend fun returnRequestListData(
        mContext: Context,
        loader: MyLoader,
        token: String,
        notFoundLayout: LinearLayout
    ) {
        _returnRequestListData.value =
            OrderWorker().returnRequestListData(mContext, loader, token, notFoundLayout)
    }

    private var _myEnquiresListData: MutableStateFlow<MyEnquiresListModal?> = MutableStateFlow(null)
    val myEnquiresListData: StateFlow<MyEnquiresListModal?> = _myEnquiresListData
    suspend fun myEnquiresListData(
        loader: MyLoader,
        token: String,
        pageNo: Int
    ) {
        val queryMap = hashMapOf<String, String>()
        queryMap["pagination[page]"] = pageNo.toString()
        queryMap["pagination[size]"] = ConstantVariable.LIST_LIMIT_30.toString()
        _myEnquiresListData.value = OrderWorker().myEnquiresListData(loader, token, queryMap)
    }

}