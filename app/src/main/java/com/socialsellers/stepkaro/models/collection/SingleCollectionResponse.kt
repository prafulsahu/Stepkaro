package com.socialsellers.stepkaro.models.collection

import com.socialsellers.stepkaro.models.product.all.ProductListItem

data class SingleCollectionResponse(
    val data: CollectionData?
)

data class CollectionData(
    val collection: CollectionDatum?,
    val products: List<ProductListItem>?
)

data class CollectionDatum(
    val id: Int,
    val name: String,
    val tag: String,
    val products: List<ProductListItem>?,
    val createdAt: String,
    val updatedAt: String,
)