package com.socialsellers.stepkaro.models.order.single

data class SingleOrderData(
    val CustomCourierId: Any,
    val OrderId: Int,
    val ShipRocketOrderItemId: Any,
    val VariantId: Int,
    val createdAt: String,
    val custom_couriers: Any,
    val id: Int,
    val is_cod_paid: Any,
    val note: Any,
    val order: Order,
    val price: Int,
    val quantity: Int,
    val selling_price: Int,
    val shipRocketOrderItem: Any,
    val status: String,
    val updatedAt: String,
    val variant: Variant
)