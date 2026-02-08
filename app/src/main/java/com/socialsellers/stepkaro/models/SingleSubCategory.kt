package com.socialsellers.stepkaro.models


data class SingleSubCategoryResponse(
    val data: CategoryData
)

data class CategoryData(
    val id: Int,
    val name: String,
    val createdAt: String,
    val updatedAt: String,
    val ThumbnailId: Int,
    val products: String,
    val sub_categories: String,
    val thumbnail: Thumbnail,
    val subCategories: List<SubCategory>
)



