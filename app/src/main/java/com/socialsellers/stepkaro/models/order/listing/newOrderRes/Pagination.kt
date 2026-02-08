package com.socialsellers.stepkaro.models.order.listing.newOrderRes

data class Pagination(
    val page: Int,
    val pageCount: Int,
    val pageSize: Int,
    val total: Int
)