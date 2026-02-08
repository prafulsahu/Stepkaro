package com.socialsellers.stepkaro.models.product.one

import com.socialsellers.stepkaro.models.product.all.ProductListItem

data class ProductOneResponse(
    val data: ProductData,
)
data class ProductData(
    val product: ProductDTO,
    val randomProducts: List<ProductListItem>?
)