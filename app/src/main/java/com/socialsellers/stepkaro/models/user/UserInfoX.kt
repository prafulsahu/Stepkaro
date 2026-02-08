package com.socialsellers.stepkaro.models.user

data class UserInfoX(
    val AvatarId: Any,
    val CartId: Any,
    val FCM_app_token: Any,
    val FCM_web_token: Any,
    val RoleId: Int,
    val addresses: List<Any>,
    val avatar:  Thumbnail?,
    val confirmed: Boolean,
    val verificationId:Int?=null,
    val country_code: String,
    val createdAt: String,
    val email: String,
    val id: Int,
    val isPremium: Boolean,
    val gst_Number:String,
    val name: String,
    val otp: String,
    val otp_expiration: String,
    val phone: String,
    val subscription: String,
    val updatedAt: String,
    val wallet_balance: Int,
    val verificationData:Thumbnail?
)
data class Thumbnail(
    val url: String
)