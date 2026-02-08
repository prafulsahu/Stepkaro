package com.socialsellers.stepkaro.models.category.fullData

import com.socialsellers.stepkaro.models.SubCategory
import com.socialsellers.stepkaro.models.product.all.ProductListItem


data class CategoryFullInfo(
    val id: Int,
    val name: String,
    val products: List<ProductListItem>?,
    val sub_categories: List<SubCategory>?,
    val slug: String,
    val thumbnail: ThumbnailXX
)

