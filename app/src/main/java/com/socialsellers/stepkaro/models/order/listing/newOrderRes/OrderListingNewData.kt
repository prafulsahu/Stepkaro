package com.socialsellers.stepkaro.models.order.listing.newOrderRes

data class OrderListingNewData(
    val CustomCourierId: Any,
    val OrderId: Int,
    val ShipRocketOrderItemId: Any,
    val VariantId: Int,
    val createdAt: String,
    val id: Int,
    val is_cod_paid: Any,
    val note: Any,
    val price: Int,
    val quantity: Int,
    val selling_price: Int,
    val status: String,
    val updatedAt: String,
    val variant: Variant,
    val payment_mode: String = "COD"
)