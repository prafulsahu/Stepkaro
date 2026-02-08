package com.socialsellers.stepkaro.models.order.single

data class Order(
    val AddressId: Int,
    val StoreUserId: Int,
    val address: Address,
    val consumer_email: String,
    val consumer_name: String,
    val consumer_phone: String,
    val createdAt: String,
    val id: Int,
    val is_paid: Boolean,
    val is_reseller_order: Boolean,
    val payment_id: Any,
    val payment_mode: String,
    val payment_order_id: String,
    val payment_signature: Any,
    val price: String,
    val slug: String,
    val updatedAt: String
)