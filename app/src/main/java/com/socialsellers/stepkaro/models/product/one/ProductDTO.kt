package com.socialsellers.stepkaro.models.product.one

data class ProductDTO(
    val id: Int,
    val cod_enabled: Boolean = false,
    val slug: String,
    val name: String,
    var description: String?,
    val thumbnail: ThumbnailX,
    val gallery: List<Gallary>?,
    val rating: Double = 0.0,
    val yt_video_link: String?,
    val variants: List<ProductVariant>,
    val enquiry_timegap: String,
    var enquiry_utc: String
)