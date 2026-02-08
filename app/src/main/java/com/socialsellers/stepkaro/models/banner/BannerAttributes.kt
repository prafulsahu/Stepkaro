package com.socialsellers.stepkaro.models.banner

import com.socialsellers.stepkaro.frags.CustomBean

data class BannerAttributes(
    val Title: String,
    val createdAt: String,
    val `data`: String,
    val desktop_thumbnail: MobileBannerAttributesDatum,
    val action: String,
    val type: String = "",
    val updatedAt: String
)
fun BannerAttributes.toCustomBean() = CustomBean(
    bannerAttributes = this
)