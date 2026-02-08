package com.socialsellers.stepkaro.dialog

data class UpdateUserRequest(
    var name: String?,
    var email: String?,
    var phone: String?,
    val gst_Number:String?,
    var AvatarId: Int?,
    val verificationId:Int? = null
)

data class UpdateGSTRequest(
    val gst_Number:String?,
)
