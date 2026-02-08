package com.socialsellers.stepkaro.models.product.all


data class ProductResponse(
    val data: List<ProductListItem>
)

data class ProductListItem(
    val category_ssa: Int = 0,
    val sub_category_ssa: Int = 0,
    val id: Int,
    val slug: String,
    val name: String,
    var description: String?,
    val thumbnail: Thumbnail,
    val variants: List<ProductVariant>?,
    val createdAt: String,
    val updatedAt: String,
    val rating: Double? = null,
    val CategoryId: Int?


    /* @SerializedName("category")
     var category_id: Int,
     @SerializedName("sub_category")
     var sub_category_id: Int,*/
)
