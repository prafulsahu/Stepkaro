package com.socialsellers.stepkaro.models

import com.socialsellers.stepkaro.models.product.one.coupon.Coupon

data class CartItem(
    var variantId: Int,
    var quantity: Int,
    var resellingPrice: Double,
    var note: String,
    var selectedCoupon: Coupon? = null
)
