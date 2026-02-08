package com.socialsellers.stepkaro.models.static_collection

data class Pagination(
    val page: Int,
    val pageCount: Int,
    val pageSize: Int,
    val total: Int
)