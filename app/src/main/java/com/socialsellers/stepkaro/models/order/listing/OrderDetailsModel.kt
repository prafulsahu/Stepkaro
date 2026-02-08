package com.socialsellers.stepkaro.models.order.listing

import java.io.Serializable

data class OrderDetailsModel(
    val createdAt: String,
    val custom_courier: CustomCourier,
    val id: Int,
    val is_cod_paid: String,
    val note: String,
    val order: Order,
    val order_price: Double,
    val product_variant: ProductVariant,
    val quantity: Int,
    val sellingPrice: Double,
    val shiprocket_order: Boolean,
    var return_request: Boolean,
    val status: String,
    val updatedAt: String,
    val shiprocket_courier: ShiprocketCourier,
    val msg: String,
    val cod_price: String
): Serializable

data class ShiprocketCourier(
    val tracking_data: TrackingData
): Serializable

data class TrackingData(
    val etd: String,
    val shipment_track: List<ShipmentTrack>,
    val shipment_track_activities: List<ShipmentTrackActivity>,
    val track_url: String
): Serializable

data class ShipmentTrack(
    val awb_code: String,
    val consignee_name: String,
    val courier_agent_details: String,
    val courier_company_id: String,
    val current_status: String,
    val delivered_date: String,
    val delivered_to: String,
    val destination: String,
    val edd: String,
    val id: Int,
    val order_id: String,
    val origin: String,
    val packages: String,
    val pickup_date: String,
    val shipment_id: String,
    val weight: String
): Serializable

data class ShipmentTrackActivity(
    val activity: String,
    val date: String,
    val location: String,
    val sr_status: String,
    val status: String
): Serializable

data class Order(
    val address: Address,
    val consumerEmail: String,
    val consumerName: String,
    val consumerPhone: String,
    val createdAt: String,
    val id: Int,
    val isPaid: Boolean,
    val isResellerOrder: Boolean,
    val paymentID: String,
    val paymentSignature: String,
    val payment_mode: String,
    val rzpayOrderId: String,
    val slug: String,
    val status: String,
    val statusUser: String,
    val updatedAt: String
): Serializable

data class Address(
    val addressLine1: String,
    val addressLine2: String,
    val area: String,
    val city: String,
    val country: String,
    val createdAt: String,
    val email: String,
    val houseNumber: String,
    val id: Int,
    val name: String,
    val phone: String,
    val pincode: String,
    val state: String,
    val updatedAt: String
): Serializable

data class ProductVariant(
    val createdAt: String,
    val id: Int,
    val isActive: Boolean,
    val name: String,
    val premiumPrice: String,
    val price: Double,
    val product: Product,
    val quantity: Int,
    val strikePrice: Double,
    val updatedAt: String
): Serializable

data class Product(
    val cod_enabled: String,
    val createdAt: String,
    val desc: String,
    val id: Int,
    val isActive: Boolean,
    val name: String,
    val shipping: String,
    val shipping_price: String,
    val slug: String,
    val thumbnail: Thumbnail,
    val updatedAt: String,
    val yt_video_link: String
): Serializable

data class Thumbnail(
    val id: Int,
    val url: String
): Serializable

data class CustomCourier(
    val courierEmail: String,
    val courierName: String,
    val createdAt: String,
    val id: Int,
    val image: Image,
    val phone: String,
    val trackingId: String,
    val updatedAt: String
): Serializable

data class Image(
    val id: Int,
    val url: String
): Serializable

