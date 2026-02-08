package com.socialsellers.stepkaro.models.product.one.coupon

data class Coupon(
    val CollectionId: Int,
    val MediaId: Int,
    val ProductId: Int,
    val active: Boolean,
    val coupon_code: String,
    val coupon_type: String,
    val createdAt: String,
    val discount_type: String,
    val discount_value: String,
    val id: Int,
    val message: String,
    val updatedAt: String,
    val valid_from: String,
    val valid_to: String
)