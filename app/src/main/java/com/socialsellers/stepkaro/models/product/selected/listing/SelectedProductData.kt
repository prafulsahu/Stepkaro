package com.socialsellers.stepkaro.models.product.selected.listing

import com.socialsellers.stepkaro.models.product.one.coupon.Coupon

data class SelectedProductData(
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
    val product_metrics: ProductMetrics,
    val product_return: Boolean,
    val rating: Double,
    val ratings: Any,
    val return_days: Int,
    val shipping_value: String,
    val shipping_value_type: String,
    val show_price: Boolean,
    val sub_category: Any,
    val tags: List<Tag>,
    val thumbnail: Thumbnail,
    val coupons: List<Coupon>? = emptyList(),
    val updatedAt: String,
    val variants: List<Variant>,
    val yt_video_link: String
)