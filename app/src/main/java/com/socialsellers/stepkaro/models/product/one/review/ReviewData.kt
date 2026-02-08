package com.socialsellers.stepkaro.models.product.one.review

import com.socialsellers.stepkaro.models.global_brand.Thumbnail


data class ReviewData(
    val AvatarId: Int? = 0,
    val ProductId: Int,
    val StoreUserId: Int,
    val avatar: Thumbnail? = null,
    val createdAt: String,
    val gallery: List<Gallery>,
    val id: Int,
    val name: String = "",
    val rating: String ="",
    val review: String="",
    val title: String="",
    val updatedAt: String="",
    val user: User? = null
)