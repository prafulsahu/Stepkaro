package com.socialsellers.stepkaro.models.user

data class WalletItem(
    val amount: Double,
    val createdAt: String,
    val id: Int,
    val reasons: String,
    val remark: String,
    val transaction_type: String,
    val updatedAt: String
)