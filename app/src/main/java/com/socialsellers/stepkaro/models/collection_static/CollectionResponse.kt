package com.socialsellers.stepkaro.models.collection_static

import com.socialsellers.stepkaro.models.product.all.ProductListItem

data class CollectionResponse(
    val id: Int,
    val tag: String,
    val updatedAt: String,
    val createdAt: String,
    val products: List<ProductListItem>,
)