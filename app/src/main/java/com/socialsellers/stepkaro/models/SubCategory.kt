package com.socialsellers.stepkaro.models

data class SubCategory(
    val id: Int,
    val name: String?,
    val thumbnail: Thumbnail?,
    val createdAt: String?,
    val updatedAt: String?,
    val category: Category?

)
data class Category(
    val id: Int,
    val name: String?
)