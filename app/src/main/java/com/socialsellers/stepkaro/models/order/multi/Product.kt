package com.socialsellers.stepkaro.models.order.multi

data class Product(
    val VariantId: Int,
    val quantity: String,
    val sellingPrice: Double,
    val coupon_code: String? = null,
//    val note: String
)