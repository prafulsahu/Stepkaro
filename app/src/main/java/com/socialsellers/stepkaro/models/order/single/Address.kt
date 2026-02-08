package com.socialsellers.stepkaro.models.order.single

data class Address(
    val StoreUserId: Int,
    val addressLine1: String,
    val addressLine2: String,
    val area: String,
    val city: String,
    val country: String,
    val countryCode: String,
    val createdAt: String,
    val houseNumber: String,
    val id: Int,
    val name: String,
    val phone: String,
    val pincode: String,
    val state: String,
    val updatedAt: String
)