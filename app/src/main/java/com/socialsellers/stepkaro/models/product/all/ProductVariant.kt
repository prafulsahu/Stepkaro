package com.socialsellers.stepkaro.models.product.all
import com.socialsellers.stepkaro.models.product.search.ProductVariant as SearchProductVariant

data class ProductVariant(
    val createdAt: String,
    val id: Int,
    val isActive: Boolean,
    val name: String,
    val premiumPrice: Double,
    val price: Double,
    val quantity: Int,
    val strike_price: Double,
    val updatedAt: String
)

fun List<SearchProductVariant>.toVariant(): List<ProductVariant> {
    return this.map { searchVariant ->
        ProductVariant(
            createdAt = searchVariant.createdAt,
            id = searchVariant.id,
            isActive = searchVariant.isActive,
            name = searchVariant.name,
            premiumPrice = searchVariant.premiumPrice?.toDoubleOrNull() ?: 0.0, // Convert String to Double
            price = searchVariant.price?.toDoubleOrNull() ?: 0.0, // Convert String to Double
            quantity = searchVariant.quantity,
            strike_price = searchVariant.strike_price?.toDoubleOrNull() ?: 0.0, // Convert String to Double
            updatedAt = searchVariant.updatedAt
        )
    }
}