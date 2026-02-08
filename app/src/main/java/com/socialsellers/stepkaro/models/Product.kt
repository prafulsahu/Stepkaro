package com.socialsellers.stepkaro.models

data class Product(
    val name: String,
    val stock: Int,
    val image: Int,
    val desc: String,
    val price: Double,
    val upPrice: Double
)