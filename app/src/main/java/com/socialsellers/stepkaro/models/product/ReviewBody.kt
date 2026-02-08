package com.socialsellers.stepkaro.models.product

data class ReviewBody(
    val ProductId: Int,
    val gallery: List<Int>,
    val rating: Float,
    val review: String,
    val title: String
)