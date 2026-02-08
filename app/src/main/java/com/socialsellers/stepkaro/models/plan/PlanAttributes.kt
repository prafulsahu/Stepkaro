package com.socialsellers.stepkaro.models.plan

data class PlanAttributes(
    val id: Int? = 0,
    val cod_allowed: Boolean,
    val createdAt: String,
    val days: Int,
    val validity: Int,
    val description: String,
    val isActive: Boolean,
    val name: String,
    val premium_pricing: Boolean,
    val prepaid_allowed: Boolean,
    val price: Double? = null,
    val quantity: Int,
    val updatedAt: String,
    val thumbnail: Thumbnail?,
)