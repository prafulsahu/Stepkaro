package com.socialsellers.stepkaro.models

data class ErrorResponse(
    val error: Error
)

data class Error(
    val status: String, val name: String, val message: String, val details: String
)