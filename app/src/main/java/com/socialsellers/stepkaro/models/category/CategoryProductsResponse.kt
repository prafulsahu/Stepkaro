package com.socialsellers.stepkaro.models.category

import com.socialsellers.stepkaro.models.SubCategory
import com.socialsellers.stepkaro.models.category.fullData.ThumbnailXX
import com.socialsellers.stepkaro.models.product.all.ProductListItem

data class CategoryProductsResponse(
    val data: CategoryData
)

data class CategoryData(
    val category: CategoryDatum,
    val Product: List<ProductListItem> = emptyList(),
)

data class CategoryDatum(
    val id: Int,
    val name: String,
    val thumbnail: ThumbnailXX
)

data class CategorySubCategoryResponse(
    val data: List<SubCategory>
)
