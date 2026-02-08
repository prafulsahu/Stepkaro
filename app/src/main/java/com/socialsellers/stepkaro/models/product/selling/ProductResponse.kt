package com.socialsellers.stepkaro.models.product.selling

data class ProductResponse(
    val data: List<ProductListItem>
)

data class ProductListItem(
    val id: Int,
    val name: String,
    val description: String,
    val is_active: Boolean,
    val cod_enabled: Boolean,
    val product_return: Boolean,
    val return_days: Int,
    val shipping_value: String,
    val enquiry_enabled: Boolean,
    val show_price: Boolean,
    val shipping_value_type: String,
    val yt_video_link: String,
    val rating: Double,
    val createdAt: String,
    val updatedAt: String,
    val CollectionStaticId: String?,
    val CategoryId: Int,
    val SubCategoryId: String?,
    val ThumbnailId: Int,
    val variants: List<Variant>,
    val thumbnail: Thumbnail,
    val category: Category,
    val tags: List<String>,
    val gallery: List<Gallery>
)

data class Variant(
    val id: Int,
    val name: String,
    val price: String,
    val premium_price: String?,
    val strike_price: String,
    val quantity: Int,
    val is_active: Boolean,
    val createdAt: String,
    val updatedAt: String,
    val ProductId: Int,
    val ThumbnailId: Int?,
    val thumbnail: String?,
    val gallery: List<String>,
    val bulk_pricings: List<String>
)

data class Thumbnail(
    val id: Int,
    val name: String,
    val path: String?,
    val url: String,
    val width: String?,
    val height: String?,
    val size: String?,
    val formats: String?,
    val createdAt: String,
    val updatedAt: String
)

data class Category(
    val id: Int,
    val name: String,
    val createdAt: String,
    val updatedAt: String,
    val ThumbnailId: Int
)

data class Gallery(
    val id: Int,
    val name: String,
    val path: String?,
    val url: String,
    val width: String?,
    val height: String?,
    val size: String?,
    val formats: String?,
    val createdAt: String,
    val updatedAt: String,
    val Product_gallery: ProductGallery
)

data class ProductGallery(
    val createdAt: String,
    val updatedAt: String,
    val ProductId: Int,
    val MediaId: Int
)

