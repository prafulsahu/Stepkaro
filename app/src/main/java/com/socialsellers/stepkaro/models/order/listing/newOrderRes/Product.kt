package com.socialsellers.stepkaro.models.order.listing.newOrderRes

data class Product(
    val CategoryId: Int,
    val CollectionStaticId: Any,
    val SubCategoryId: Any,
    val ThumbnailId: Int,
    val category: Category,
    val cod_enabled: Boolean,
    val collections: List<Collection>,
    val createdAt: String,
    val description: String,
    val enquiry_enabled: Boolean,
    val gallery: List<Any>,
    val id: Int,
    val is_active: Boolean,
    val name: String,
    val product_return: Boolean,
    val rating: Double,
    val return_days: Int,
    val shipping_value: String,
    val shipping_value_type: String,
    val show_price: Boolean,
    val thumbnail: Thumbnail,
    val updatedAt: String,
    val yt_video_link: String
)