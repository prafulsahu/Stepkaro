package com.socialsellers.stepkaro.models.variant.selectedListing

data class VariantSelectedListingItem(
    val id: Int,
    val isActive: Boolean,
    val name: String,
    val premiumPrice: Double,
    val price: Double,
    val product: Product,
    val cod_enabled: Boolean=false,
    val quantity: Int,
    val strikePrice: Double,
    val bulk_pricings: List<BulkPricingItem>
)