package com.socialsellers.stepkaro.models.product.search

import com.google.gson.annotations.SerializedName
import com.socialsellers.stepkaro.models.product.all.Meta

data class ProductSearchList(
    val meta: Meta,
    val data: List<DataSearchList>
)

data class DataSearchList(
    val category: Category,
    val cod_enabled: Boolean,
    val createdAt: String,
    val desc: String,
    val gallery: List<Gallery>,
    val id: Int,
    val isActive: Boolean,
    val name: String,
    val variants: List<ProductVariant>,
    val shipping: String,
    val shipping_price: String,
    val slug: String,
    val thumbnail: ThumbnailX,
    val updatedAt: String,
    val yt_video_link: String,

    @SerializedName("CategoryId") // ✅ Match API field
val CategoryId: Int? // ✅ Ensure correct field name
)

data class Category(
    val createdAt: String,
    val id: Int,
    val name: String,
    val slug: String,
    val updatedAt: String
)

data class Gallery(
    val alternativeText: String,
    val caption: String,
    val createdAt: String,
    val ext: String,
    val folderPath: String,
    val formats: Formats,
    val id: Int,
    val name: String,
    val previewUrl: String,
    val provider: String,
    val provider_metadata: String,
    val updatedAt: String,
    val url: String,
)

data class Formats(
    val medium: Medium,
    val small: Small,
    val thumbnail: Thumbnail
)

data class Medium(
    val name: String,
    val url: String
)

data class Small(
    val name: String,
    val url: String
)

data class Thumbnail(
    val ext: String,
    val hash: String,
    val height: Int,
    val mime: String,
    val name: String,
    val size: Double,
    val url: String,
    val width: Int
)

data class ThumbnailX(
    val alternativeText: String?,
    val caption: String?,
    val createdAt: String,
    val formats: Formats,
    val id: Int,
    val name: String,
    val previewUrl: String,
    val provider: String,
    val url: String
)

data class ProductVariant(
    val createdAt: String,
    val id: Int,
    val isActive: Boolean,
    val name: String,
    val premiumPrice: String?,
    val price: String?,
    val quantity: Int,
    val strike_price: String?,
    val updatedAt: String
)