package com.socialsellers.stepkaro.models.global_brand

data class AttributesX(
    val url: String,
    val formats: Newformats?
)

data class Newformats(
    val thumbnail: Thumbnail?,
    val small: Thumbnail,
    val large: Thumbnail
)

data class Thumbnail(
    val url: String?
)