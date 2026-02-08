package com.socialsellers.stepkaro.models.stories

import com.socialsellers.stepkaro.models.category.list.Category
import com.socialsellers.stepkaro.models.product.all.Thumbnail
import com.socialsellers.stepkaro.models.product.all.ProductListItem
import com.socialsellers.stepkaro.models.product.all.ProductVariant
import com.socialsellers.stepkaro.models.product.selected.listing.Variant

data class StoriesProduct(
    val CategoryId: Int,
    val CollectionStaticId: Any,
    val StoryProduct: StoryProduct,
    val SubCategoryId: Any,
    val ThumbnailId: Int,
    val cod_enabled: Boolean,
    val createdAt: String,
    val description: String,
    val enquiry_enabled: Boolean,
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
    val variants: List<Variant>,
    val yt_video_link: Any,
    val category: Category?
)

fun StoriesProduct.toProductListItem(): ProductListItem {
    return ProductListItem(
        id = this.id,
        thumbnail = this.thumbnail,
        slug = this.name,
        name = this.name,
        description = this.description,
        variants = this.variants.map {
            ProductVariant(
                createdAt = it.createdAt,
                updatedAt = it.updatedAt,
                id = it.id,
                price = it.price.toDoubleOrNull() ?: 0.0,
                premiumPrice = it.premium_price?.toDoubleOrNull() ?: 0.0,
                quantity = it.quantity,
                strike_price = it.strike_price.toDoubleOrNull() ?: 0.0,
                isActive = it.is_active,
                name = it.name
            )
        },
        rating = this.rating.toDouble(),
        createdAt = this.createdAt,
        updatedAt = this.updatedAt,
        CategoryId = this.category?.id ?: 0
    )
}
