package com.socialsellers.stepkaro.models.pincode

data class PinCodeResultItem(
    val Message: String,
    val PostOffice: List<PostOffice>?,
    val Status: String
)