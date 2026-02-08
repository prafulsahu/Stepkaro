package com.socialsellers.stepkaro.models.product

import com.socialsellers.stepkaro.models.product.all.ProductListItem

data class SelectProductResponse(
    val data: List<ProductListItem>
)
