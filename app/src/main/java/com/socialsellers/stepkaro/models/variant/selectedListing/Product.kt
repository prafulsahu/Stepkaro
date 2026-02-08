package com.socialsellers.stepkaro.models.variant.selectedListing

data class Product(
    val createdAt: String,
    val desc: String,
    val id: Int,
    val name: String,
    val slug: String,
    val thumbnail: Thumbnail,
    val updatedAt: String,
    val shipping_price: String,
    val shipping: String
)