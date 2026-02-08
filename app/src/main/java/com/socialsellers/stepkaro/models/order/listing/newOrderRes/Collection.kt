package com.socialsellers.stepkaro.models.order.listing.newOrderRes

data class Collection(
    val CollectionProduct: CollectionProduct,
    val ProductId: Any,
    val ThumbnailId: Int,
    val createdAt: String,
    val id: Int,
    val name: String,
    val updatedAt: String
)