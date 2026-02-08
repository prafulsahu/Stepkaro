package com.socialsellers.stepkaro.models.product.selected.listing

import com.socialsellers.stepkaro.models.product.one.coupon.Coupon

data class Collection(
    val CollectionProduct: CollectionProduct,
    val ProductId: Any,
    val ThumbnailId: Int,
    val createdAt: String,
    val id: Int,
    val name: String,
    val updatedAt: String,
    val coupons: List<Coupon>? = emptyList(),
)