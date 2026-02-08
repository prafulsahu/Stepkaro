package com.socialsellers.stepkaro.models.variant.one

data class Attributes(
    val createdAt: String,
    val isActive: Boolean,
    val name: String,
    val premiumPrice: Double,
    val price: Double,
    val product: Product,
    val quantity: Int,
    val strikePrice: Double,
    val updatedAt: String,
    val bulk_pricings:BulkPricings
)