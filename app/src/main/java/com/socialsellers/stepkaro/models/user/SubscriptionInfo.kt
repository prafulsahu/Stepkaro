package com.socialsellers.stepkaro.models.user

data class SubscriptionInfo(
    val createdAt: String,
    val id: Int,
    val paymentId: String,
    val paymentSignature: String,
    val plan: Plan,
    val slug: String,
    val updatedAt: String,
    val validFrom: String,
    val validTo: String
)