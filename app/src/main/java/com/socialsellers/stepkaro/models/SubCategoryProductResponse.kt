package com.socialsellers.stepkaro.models

import com.socialsellers.stepkaro.models.product.all.ProductListItem

data class SubCategoryProductResponse(
    val data: ProductData
)

data class ProductData(
    val Sub_category: SubCategoryData,
    val Product: List<ProductListItem>
)

data class SubCategoryData(
    val id: Int,
    val name: String,
    val thumbnail: Thumbnail?
)


