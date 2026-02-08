package com.socialsellers.stepkaro.models.cart.cart_response

data class Variant(
    val CartVariant: CartVariant,
    val ProductId: Int,
    val ThumbnailId: Any,
    val createdAt: String,
    val id: Int,
    val is_active: Boolean,
    val name: String,
    val premium_price: Any,
    val price: String,
    val quantity: Int,
    val strike_price: String,
    val thumbnail: Any,
    val updatedAt: String
)