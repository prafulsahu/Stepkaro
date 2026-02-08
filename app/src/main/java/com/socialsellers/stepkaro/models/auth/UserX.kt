package com.socialsellers.stepkaro.models.auth

data class UserX(
    val AvatarId: Any,
    val CartId: Any,
    val FCM_app_token: Any,
    val FCM_web_token: Any,
    val RoleId: Int,
    val avatar: Any,
    val confirmed: Boolean,
    val country_code: String,
    val createdAt: String,
    val email: String,
    val id: Int,
    val isPremium: Boolean,
    val name: String,
    val otp: String,
    val otp_expiration: String,
    val password: String,
    val password_reset_token: Any,
    val phone: String,
    val updatedAt: String,
    val wallet_balance: Int
)