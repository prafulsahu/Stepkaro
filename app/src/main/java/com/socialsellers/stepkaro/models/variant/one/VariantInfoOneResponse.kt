package com.socialsellers.stepkaro.models.variant.one

data class VariantInfoOneResponse(
    val id: Int,
    val createdAt: String,
    val is_active: Boolean,
//    val isActive: Boolean,
    val name: String,
    val premiumPrice: Double,
    val price: Double,
    val product: Product,
    val quantity: Int,
    val strikePrice: Double,
    val pieces : Int,
    val updatedAt: String,
    val bulk_pricings: List<BulkPricings>
)