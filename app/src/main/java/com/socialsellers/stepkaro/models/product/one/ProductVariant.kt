package com.socialsellers.stepkaro.models.product.one

data class ProductVariant(
    val createdAt: String,
    val id: Int,
    val isActive: Boolean,
    val name: String,
    val premiumPrice: Double,
    val price: Double,
    val publishedAt: String,
    val quantity: Int,
    val strike_price: Double,
    val pieces : Int ? = null,
    val updatedAt: String
)