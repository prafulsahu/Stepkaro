package com.socialsellers.stepkaro.models.marquee

data class MarqueeData(
    val ImageId: Int,
    val active: Boolean,
    val createdAt: String,
    val id: Int,
    val image: Image,
    val name: String,
    val updatedAt: String
)