package com.socialsellers.stepkaro.models.cart.cart_response

data class CartData(
    val StoreUserId: Int,
    val Variants: List<Variant>,
    val createdAt: String,
    val id: Int,
    val totalPrice: Int,
    val updatedAt: String
)