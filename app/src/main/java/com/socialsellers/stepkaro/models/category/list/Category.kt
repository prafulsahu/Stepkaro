package com.socialsellers.stepkaro.models.category.list

data class Category(
    val createdAt: String,
    val id: Int,
    val name: String,
    val slug: String,
    val thumbnail: Thumbnail?=null,
    val updatedAt: String
)