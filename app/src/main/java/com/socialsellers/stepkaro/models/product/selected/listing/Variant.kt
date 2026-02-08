package com.socialsellers.stepkaro.models.product.selected.listing

data class Variant(
    val ProductId: Int,
    val ThumbnailId: Any,
    val createdAt: String,
    val gallery: List<Any>,
    val id: Int,
    val pieces:Int?,
    val is_active: Boolean,
    val name: String,
    val premium_price: String?,
    val price: String,
    val quantity: Int,
    val strike_price: String,
    val thumbnail: Any,
    val updatedAt: String
)
