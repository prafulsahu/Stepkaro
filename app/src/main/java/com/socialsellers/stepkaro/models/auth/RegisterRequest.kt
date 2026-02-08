package com.socialsellers.stepkaro.models.auth

data class RegisterRequest(
//    val email: String,
    val name: String,
//    val username: String,
    val phone:String,
    val password:String,
    val state:String,
    val city:String
)