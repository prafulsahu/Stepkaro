package com.socialsellers.stepkaro.models.category.fullData

data class Product(
    val id: Int,
    val slug: String,
    val name: String,
    val desc: String,
    val thumbnail: Thumbnail,
    val variants: List<ProductVariant>?,
    val createdAt: String,
    val updatedAt: String
)


