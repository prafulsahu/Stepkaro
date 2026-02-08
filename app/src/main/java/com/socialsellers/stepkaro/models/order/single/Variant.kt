package com.socialsellers.stepkaro.models.order.single

data class Variant(
    val ProductId: Int,
    val ThumbnailId: Any,
    val bulk_pricings: List<Any>,
    val createdAt: String,
    val gallery: List<Any>,
    val id: Int,
    val is_active: Boolean,
    val name: String,
    val premium_price: Any,
    val price: String,
    val product: Product,
    val quantity: Int,
    val strike_price: String,
    val thumbnail: Any,
    val updatedAt: String
)