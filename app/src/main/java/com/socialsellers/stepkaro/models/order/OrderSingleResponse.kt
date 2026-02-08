package com.socialsellers.stepkaro.models.order

data class OrderSingleResponse(
    val amount: Int? = null,
    val amount_due: Int? = null,
    val amount_paid: Int? = null,
    val attempts: Int? = null,
    val created_at: Int? = null,
    val currency: String? = null,
    val entity: String? = null,
    val id: String? = null,
    val order_slug: String? = null,
    val status: String? = null,
    val message: String? = null,
    val base64: String? = null,
    val checksum: String? = null,
    val apiEndPoint: String? = null,
)
data class CheckOutOrderRes(
    val data: OrderSingleResponse
)

data class BankDetailsResponse(
    val data: List<BankDetail>,
    val message: String
)

data class BankDetail(
    val id: Int,
    val qr: String,
    val bank_name: String,
    val account_holder_name: String,
    val ifsc_code: String,
    val account_number: String,
    val createdAt: String,
    val updatedAt: String
)

data class FileUploadResponse(
    val id: Int,
    val name: String,
    val url: String,
    val updatedAt: String,
    val createdAt: String,
    val path: String?,
    val width: Int?,
    val height: Int?,
    val size: Double?,
    val formats: String?
)

data class addMoneyResponse(
    val success: Boolean,
    val message: String
)
