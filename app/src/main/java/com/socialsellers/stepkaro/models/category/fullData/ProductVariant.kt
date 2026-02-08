package com.socialsellers.stepkaro.models.category.fullData

data class ProductVariant(
    val createdAt: String,
    val id: Int,
    val isActive: Boolean,
    val name: String,
    val premiumPrice: Double,
    val price: Double,
    val quantity: Int,
    val strikePrice: Double,
    val updatedAt: String
)