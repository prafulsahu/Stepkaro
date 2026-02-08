package com.socialsellers.stepkaro.models.address.post

data class AddressAddReq(
    val addressLine1: String?,
    val addressLine2: String?,
    val city: String?,
    val country: String?,
    val houseNumber: String?=null,
    val name: String?,
    val phone: String?,
//    val email: String?,
    val area: String?,
    val pincode: String?,
    val state: String?,
    val countryCode: String = "+91",
    val transportName :String? = null,
    val bookingStation :String? = null,
)