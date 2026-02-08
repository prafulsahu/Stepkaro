package com.socialsellers.stepkaro.models.auth

data class AuthResponse(
    val data: AuthResponseDatum
)

data class AuthResponseDatum(
    val jwt: String,
    val user: UserX
)