package com.socialsellers.stepkaro.models.order

data class SingleOrderBody(
    val addressID: Int,
    val conEmail: String,
    val conName: String,
    val conPhone: String?=null,
    val isResellerOrder: Boolean,
    val payment_mode: String,
    val product_variant_id: String,
    val quantity: String,
    val sellingPrice: Double?=null
)