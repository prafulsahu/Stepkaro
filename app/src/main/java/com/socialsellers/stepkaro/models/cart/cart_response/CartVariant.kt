package com.socialsellers.stepkaro.models.cart.cart_response

data class CartVariant(
    val CartId: Int,
    val VariantId: Int,
    val createdAt: String,
    val quantity: Int,
    val updatedAt: String
)