package com.socialsellers.stepkaro.models.user.bankdetails

data class BankDetails constructor(
    val bank_name: String?,
    val account_number: String?,
    val ifsc_code: String?,
    val upi_id: String?,
    val id: String? = null
)