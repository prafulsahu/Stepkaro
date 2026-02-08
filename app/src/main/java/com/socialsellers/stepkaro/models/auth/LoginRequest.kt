package com.socialsellers.stepkaro.models.auth

data class LoginRequest(
    val email: String,
    val password: String
)