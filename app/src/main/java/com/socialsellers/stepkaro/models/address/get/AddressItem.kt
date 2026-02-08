package com.socialsellers.stepkaro.models.address.get

data class AddressItem(
    val addressLine1: String,
    val addressLine2: String?,
    val city: String,
    val area:String,
    val country: String,
    val createdAt: String,
    val houseNumber: String,
    val name: String,
    val phone: String,
    val email: String,
    val pincode: String,
    val state: String,
    val transportName:String,
    val bookingStation:String,
    val updatedAt: String,
    val id: Int
)