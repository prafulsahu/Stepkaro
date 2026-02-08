package com.socialsellers.stepkaro.models.collection

data class ProductVariant(
    val createdAt: String,
    val id: Int,
    val isActive: Boolean,
    val name: String,
    val premiumPrice: Int,
    val price: Int,
    val quantity: Int,
    val strikePrice: Int,
    val updatedAt: String
)