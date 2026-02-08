package com.socialsellers.stepkaro.models.variant.selectedListing

data class BulkPricingItem(
    val from: Int,
    val id: Int,
    val premiumPrice: Double?,
    val price: Double,
    val to: Int
)