package com.socialsellers.stepkaro.models

data class PhoneNumberAndOTP(
    val phone: String,
    val otp: String? = null
)
