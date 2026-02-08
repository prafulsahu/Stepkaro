package com.socialsellers.stepkaro.models.product.selected.listing

data class ProductMetrics(
    val ProductId: Int,
    val createdAt: String,
    val id: Int,
    val ordered_count: Int,
    val return_count: Int,
    val revenue_generated: Int,
    val shares_count: Int,
    val updatedAt: String,
    val view_count: Int
)