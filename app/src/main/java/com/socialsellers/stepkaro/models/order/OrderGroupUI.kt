package com.socialsellers.stepkaro.models.order

data class OrderGroupUI(
    val orderId: Int,
    val createdAt: String,
    val thumbnailUrl: String?,
    val itemCount: Int,        // number of items in order
    val totalAmount: Int,      // sum of price
    val paymentMode: String?
)
