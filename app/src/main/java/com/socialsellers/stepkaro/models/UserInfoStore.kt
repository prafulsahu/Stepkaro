package com.socialsellers.stepkaro.models

data class UserInfoStore(
    val jwt:String?,
    val id:Int?,
    val username:String?,
    val email:String?,
    val confirmed:Boolean?,
    val blocked:Boolean?
)
