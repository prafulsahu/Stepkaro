package com.socialsellers.stepkaro.models.global

data class GlobalResponse(val data: GlobalDatum?)
data class GlobalDatum(
    val cod_prepaid: Double?,
    val codPrepaidAmountType: String?,
    val shippingPrice: Double?,
    val subscriptionPrice: Double?,
    val razorpay_key: String? = "",
    val withdrawLimit: Double?,
    val selected_payment_gateway: String?, //PHONEPE RAZORPAY CASHFREE NONE
    val cashfree_client_id: String?,
    val shippingPrice_type: String?, //PRICE PERCENTAGE
    val phonepe_appID: String?,
    val phonepe_merchant_id: String?,
    val phonepe_merchant_key: String?,
    val phonepe_key_index: String?,
    val user_verification_method: String? = null,
)