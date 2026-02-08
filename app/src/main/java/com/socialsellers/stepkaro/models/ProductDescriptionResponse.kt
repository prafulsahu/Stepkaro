package com.socialsellers.stepkaro.models

class ProductDescriptionResponse(
    val data: List<ProductDescriptionData>?,
    val error: String?
)

data class ProductDescriptionData(
    val id: String,
    val desc: String
)


