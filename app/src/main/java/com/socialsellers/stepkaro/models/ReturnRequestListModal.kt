package com.socialsellers.stepkaro.models

data class ReturnRequestListModal(
    val createdAt: String,
    val id: Int,
    val note: String,
    val status: String,
    val order_product: OrderProduct,
    val updatedAt: String
)

data class OrderProduct(
    val createdAt: String,
    val id: Int,
    val is_cod_paid: Boolean,
    val note: String,
    val order: Order,
    val order_price: String,
    val product_variant: ProductVariant,
    val quantity: Int,
    val sellingPrice: String,
    val status: String,
    val updatedAt: String
)

data class Order(
    val id: Int,
    val slug: String
)

data class ProductVariant(
    val id: Int,
    val name: String,
    val product: ProductReturnRequest
)

data class ProductReturnRequest(
    val id: Int,
    val name: String,
    val thumbnail: ThumbnailReturnRequest
)

data class ThumbnailReturnRequest(
    val url: String
)