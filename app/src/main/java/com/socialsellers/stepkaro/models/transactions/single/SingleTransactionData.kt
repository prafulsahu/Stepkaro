package com.socialsellers.stepkaro.models.transactions.single

data class SingleTransactionData(
    val StoreUserId: Int,
    val amount: String,
    val createdAt: String,
    val id: Int,
    val mode: String,
    val purpose: String,
    val remark: String,
    val txn_id: String,
    val txn_type: String,
    val updatedAt: String
)