package com.socialsellers.stepkaro.models.tutorials

data class Pagination(
    val page: Int,
    val pageCount: Int,
    val pageSize: Int,
    val total: Int
)