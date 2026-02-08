package com.socialsellers.stepkaro.models.product.all

data class Pagination(
    val page: Int,
    val pageCount: Int,
    val pageSize: Int,
    val total: Int
)