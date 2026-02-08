package com.socialsellers.stepkaro.models.order.single

data class SingleOrderRes(
    val `data`: SingleOrderData
//    val data: SingleOrderDatas
)

data class SingleOrderResponse(
    val data: SingleOrderDatas
)
data class SingleOrderDatas(
    val id: Int,
    val slug: String,
    val payment_order_id: String?,
    val payment_id: String?,
    val payment_signature: String?,
    val price: String,
    val payment_mode: String,
    val is_paid: Boolean,
    val consumer_name: String,
    val consumer_email: String?,
    val consumer_phone: String,
    val is_reseller_order: Boolean,
    val gstPercentage: String?,
    val gstPrice: String?,
    val is_self_pickup: Boolean,
    val self_pickup_address: String?,
    val createdAt: String,
    val updatedAt: String,
    val AddressId: Int,
    val StoreUserId: Int,
    val orderVariants: List<OrderVariant>,
    val address: OrderAddress
)

data class OrderVariant(
    val id: Int,
    val quantity: Int,
    val price: Int,
    val selling_price: Int,
    val status: String,
    val is_cod_paid: Boolean?,
    val note: String?,
    val selectedSize: String?,
    val createdAt: String,
    val updatedAt: String,
    val VariantId: Int,
    val OrderId: Int,
    val ShipRocketOrderItemId: Int?,
    val CustomCourierId: Int?,
    val variant: Variants
)

data class Variants(
    val id: Int,
    val name: String,
    val price: String,
    val pieces: Int,
    val premium_price: String?,
    val strike_price: String?,
    val booking_price: String?,
    val quantity: Int,
    val is_active: Boolean,
    val createdAt: String,
    val updatedAt: String,
    val ProductId: Int,
    val PrimaryAttributeId: Int,
    val SecondaryAttributeId: Int,
    val ThumbnailId: Int?,
    val thumbnail: Thumbnail?,
    val product: Products
)

data class Products(
    val id: Int,
    val name: String,
    val description: String,
    val return_days: Int,
    val thumbnail: Thumbnails
)

data class Thumbnails(
    val id: Int,
    val name: String,
    val path: String?,
    val url: String,
    val width: Int?,
    val height: Int?,
    val size: Int?,
    val formats: String?,
    val createdAt: String,
    val updatedAt: String
)

data class OrderAddress(
    val id: Int,
    val name: String,
    val houseNumber: String,
    val addressLine1: String,
    val countryCode: String,
    val phone: String,
    val pincode: String,
    val city: String,
    val state: String,
    val country: String,
    val addressLine2: String,
    val area: String,
    val transportName: String?,
    val bookingStation: String?,
    val createdAt: String,
    val updatedAt: String,
    val StoreUserId: Int
)


