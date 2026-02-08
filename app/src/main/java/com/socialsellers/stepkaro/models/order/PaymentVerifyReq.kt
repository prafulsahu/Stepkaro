package com.socialsellers.stepkaro.models.order

data class PaymentVerifyReq(
    val razorpay_order_id: String,
    val razorpay_payment_id: String,
    val razorpay_signature: String
)