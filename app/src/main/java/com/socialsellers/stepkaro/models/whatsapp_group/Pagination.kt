package com.socialsellers.stepkaro.models.whatsapp_group

data class Pagination(
    val page: Int,
    val pageCount: Int,
    val pageSize: Int,
    val total: Int
)