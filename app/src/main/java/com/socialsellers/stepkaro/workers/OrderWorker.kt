package com.socialsellers.stepkaro.workers

import android.content.Context
import android.util.Log
import android.widget.LinearLayout
import androidx.core.view.isVisible
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.razorpay.PaymentData
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.Temp
import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.models.MyEnquiresListModal
import com.socialsellers.stepkaro.models.ReturnRequestListModal
import com.socialsellers.stepkaro.models.order.OrderSingleResponse
import com.socialsellers.stepkaro.models.order.PaymentVerifyReq
import com.socialsellers.stepkaro.models.order.SingleOrderBody
import com.socialsellers.stepkaro.models.order.addMoneyResponse
import com.socialsellers.stepkaro.models.order.listing.UploadImagesModal
import com.socialsellers.stepkaro.models.order.listing.newOrderRes.OrderListingResponseNew
import com.socialsellers.stepkaro.models.order.multi.MultiOrderReq
import com.socialsellers.stepkaro.models.order.single.SingleOrderRes
import com.socialsellers.stepkaro.models.order.single.SingleOrderResponse
import com.socialsellers.stepkaro.models.product.ReviewBody
import com.socialsellers.stepkaro.utils.MyLoader
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.api_call_helper.ApiCallHelper
import okhttp3.MultipartBody
import okhttp3.RequestBody

class OrderWorker {

    val api = ApiInstance.get()

    suspend fun placeSingleOrder(token: String, orderBody: SingleOrderBody): OrderSingleResponse? {
        val call = api.createSingleOrder(token, orderBody)
        if (call.isSuccessful) {
            if (call.code() == 200) {
                return call.body()
            }
        }
        return null
    }

    suspend fun addMoneyRequest(token: String, orderBody: MultiOrderReq):addMoneyResponse? {
        val call = api.addMoneyRequest(token, orderBody)
        if (call.isSuccessful) {
            if (call.code() == 200) {
                if (call.body() != null) {
                    return call.body()
                }
            }
        }
        return null
    }


    suspend fun placeMultiOrder(token: String, orderBody: MultiOrderReq): OrderSingleResponse? {
        val pg = Temp.globalData?.data?.selected_payment_gateway
        Log.d("placeMultiOrder", "placeMultiOrder: $pg")
        val call =
            when (pg) {
            com.socialsellers.stepkaro.Constants.PaymentGateway.PhonePe.value -> {
//                orderBody.payment_instrument_target = "com.phonepe.app"
//                orderBody.payment_instrument_type = "UPI_INTENT"
                api.checkoutCartPhonePe(token, orderBody)
            }

            com.socialsellers.stepkaro.Constants.PaymentGateway.RazorPay.value -> {
                api.checkoutCartRazorPay(token, orderBody)
            }

            else -> {
                api.checkoutCartRazorPay(token, orderBody)
            }
        }
        Log.d("placeMultiOrder", "placeMultiOrder: $call")

        if (call == null) {
            return call
        }

        if (call.isSuccessful) {
            if (call.code() == 200) {
                if (call.body() != null) {
                    return call.body()?.data
                }
            }
        }
        return null
    }

    suspend fun placeMultiWallet(token: String, orderBody: MultiOrderReq): OrderSingleResponse?{
        val call = api.checkoutCartWallet(token, orderBody)
        if (call == null) {
            return call
        }

        if (call.isSuccessful) {
            if (call.code() == 200) {
                if (call.body() != null) {
                    return call.body()?.data
                }
            }
        }
        return null
    }

    suspend fun verifyOrder(paymentData: PaymentData, token: String): Boolean {
        val data = PaymentVerifyReq(
            razorpay_order_id = paymentData.orderId,
            razorpay_payment_id = paymentData.paymentId,
            razorpay_signature = paymentData.signature
        )

        val call = api.verifyOrder(token, data)
        if (call.isSuccessful) {
            if (call.code() == 200) {
                return true
            }
        }
        return false
    }

    suspend fun listOrder(token: String, query: Map<String, String>): OrderListingResponseNew? {
        val call = api.listOrders(token, query)

        Log.d("Order work", "listOrder: $token")


        if (call.isSuccessful) {
            if (call.code() == 200) return call.body()
        }
        return null
    }

    suspend fun getStoreUsers(token: String, page: Int, pageSize: Int): OrderListingResponseNew? {
        val call = api.getStoreUsers(page, pageSize, "$token")
        if (call.isSuccessful && call.code() == 200) {
            return call.body()
        }
        return null
    }

    suspend fun orderDetails(token: String, orderId: String): SingleOrderResponse? {
        val call = api.orderDetails(token, orderId)


        if (call.isSuccessful) {
            if (call.code() == 200) return call.body()
        }
        return null
    }

    suspend fun uploadImages(
        mContext: Context, loader: MyLoader, token: String, imagesData: Array<MultipartBody.Part?>
    ): List<UploadImagesModal>? {
        val call = api.uploadImages(token, imagesData)

        if (call.isSuccessful) {
            if (call.code() == 200) return call.body()
        } else {
//            val mainOBJ = JSONObject(call.errorBody()?.string())
//             MyUtils.toastError(mContext, mainOBJ.getString("message"))
            MyUtils.toastError(mContext, mContext.getString(R.string.try_again))
            loader.dismiss()
            return null
        }
        return null
    }

    suspend fun uploadReviewImages(
        mContext: Context, token: String, imagesData: RequestBody
    ): List<UploadImagesModal>? {
        val call = api.uploadReviewImages(token, imagesData)

        if (call.isSuccessful) {
            if (call.code() == 200) return call.body()
        } else {
            MyUtils.toastError(mContext, mContext.getString(R.string.try_again))
            return null
        }
        return null
    }

    suspend fun returnRequest(
        mContext: Context, loader: MyLoader, token: String, orderID: String, data: JsonObject
    ): JsonElement? {
        val call = api.returnRequest(token, orderID, data)

        if (call.isSuccessful) {
            if (call.code() == 200) return call.body()
        } else {/*val mainOBJ = JSONObject(call.errorBody()?.string())
            MyUtils.toastError(mContext, mainOBJ.getString("message"))*/
            MyUtils.toastError(mContext, mContext.getString(R.string.try_again))
            loader.dismiss()
            return null
        }
        return null
    }

    suspend fun returnRequestListData(
        mContext: Context, loader: MyLoader, token: String, notFoundLayout: LinearLayout
    ): List<ReturnRequestListModal>? {
        val call = api.returnRequestListData(token)

        if (call.isSuccessful) {
            if (call.code() == 200) return call.body()
        } else {
            loader.dismiss()
            notFoundLayout.isVisible = true
            return null
        }
        return null
    }

    suspend fun myEnquiresListData(
        loader: MyLoader, token: String, query: Map<String, String>
    ): MyEnquiresListModal? {
        val call = api.myEnquiresListData(token, query)

        if (call.isSuccessful) {
            if (call.code() == 200) return call.body()
        } else {
            loader.dismiss()
            return null
        }
        return null
    }

    suspend fun getInvoice(token: String, id: String) =
        ApiCallHelper().apiCall { api.getInvoice(token, id) }


    suspend fun createReview(
        token: String, body: ReviewBody
    ): Any? {
        val call = api.createReview(token = token, body = body)

        if (call.isSuccessful) {
            if (call.code() == 200) return call.body()
        } else {
            return null
        }
        return null
    }

    suspend fun cancelOrderVariant(token: String, orderId: Int): Boolean {
        val call = api.cancelOrderVariant(token, orderId)

        return if (call.isSuccessful) {
            call.code() == 200
        } else {
            false
        }
    }
}