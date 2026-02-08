package com.socialsellers.stepkaro.models.address.get

data class Pagination(
    val page: Int,
    val pageCount: Int,
    val pageSize: Int,
    val total: Int
)