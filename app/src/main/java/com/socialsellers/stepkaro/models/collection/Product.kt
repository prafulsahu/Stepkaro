package com.socialsellers.stepkaro.models.collection

data class Product(
    val createdAt: String,
    val desc: String,
    val id: Int,
    val name: String,
    val variants: List<ProductVariant>,
    val slug: String,
    val thumbnail: List<Thumbnail>,
    val updatedAt: String
)