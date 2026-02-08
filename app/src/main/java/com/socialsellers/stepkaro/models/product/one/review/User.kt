package com.socialsellers.stepkaro.models.product.one.review

data class User(
    val avatar: Avatar? = null,
    val id: Int,
    val name: String? = null
)
data class Avatar(
    val url: String
)