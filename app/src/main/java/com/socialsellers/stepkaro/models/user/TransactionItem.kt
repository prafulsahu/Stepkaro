package com.socialsellers.stepkaro.models.user

data class TransactionItem(
    val amount: Double,
    val createdAt: String,
    val id: Int,
    val mode: String,
    val purpose: String,
    val remark: String,
    val txn_id: String,
    val txn_type: String,
    val updatedAt: String
)