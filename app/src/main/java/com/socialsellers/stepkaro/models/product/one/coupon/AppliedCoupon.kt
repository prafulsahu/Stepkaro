package com.socialsellers.stepkaro.models.product.one.coupon

data class AppliedCoupon(
    val variantId: Int,
    val coupon: Coupon,
    val amount: Double = 0.0,
    val quantity: Int = 0,
)

