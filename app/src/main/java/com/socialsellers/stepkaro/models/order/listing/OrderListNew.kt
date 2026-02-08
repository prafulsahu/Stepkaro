package com.socialsellers.stepkaro.models.order.listing

import com.socialsellers.stepkaro.models.product.all.Meta

data class OrderListNew(
    val `data`: List<DataNewEb>,
    val meta: Meta
)

data class DataNewEb(
    val createdAt: String,
    val id: Int,
    val is_cod_paid: String,
    val note: String,
    val order: OrderNewEb,
    val order_price: Double,
    val product_variant: ProductVariantNewEb,
    val quantity: Int,
    val sellingPrice: String,
    val status: String,
    val updatedAt: String
)

data class OrderNewEb(
    val address: AddressNewEb,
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
    val updatedAt: String,
    val users_permissions_user: UsersPermissionsUserNewEb
)

data class AddressNewEb(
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
)

data class UsersPermissionsUserNewEb(
    val avatar: AvatarNewEb,
    val businessName: String,
    val confirmationToken: String,
    val countryCode: String,
    val createdAt: String,
    val email: String,
    val fcmToken: String,
    val id: Int,
    val isAdmin: Boolean,
    val isPremium: Boolean,
    val name: String,
    val ordersCount: Int,
    val otp: String,
    val otp_expiration: String,
    val password: String,
    val personal_id: String,
    val phone: String,
    val profit: String,
    val provider: String,
    val resetPasswordToken: String,
    val resetTokenExpiration: String,
    val shares: String,
    val updatedAt: String,
    val username: String,
    val wallet_balance: Double
)

data class AvatarNewEb(
    val alternativeText: String,
    val caption: String,
    val createdAt: String,
    val ext: String,
    val folderPath: String,
    val formats: FormatsNewEb,
    val hash: String,
    val id: Int,
    val mime: String,
    val name: String,
    val previewUrl: String,
    val provider: String,
    val provider_metadata: String,
    val updatedAt: String,
    val url: String
)

data class FormatsNewEb(
    val thumbnail: ThumbnailNewEb
)

data class ThumbnailNewEb(
    val ext: String,
    val hash: String,
    val mime: String,
    val name: String,
    val path: String,
    val url: String
)

data class ProductVariantNewEb(
    val createdAt: String,
    val id: Int,
    val isActive: Boolean,
    val name: String,
    val premiumPrice: String,
    val price: Double,
    val product: ProductNewEb,
    val quantity: Int,
    val strikePrice: Double,
    val updatedAt: String
)

data class ProductNewEb(
    val createdAt: String,
    val desc: String,
    val id: Int,
    val isActive: Boolean,
    val name: String,
    val shipping: String,
    val shipping_price: Double,
    val slug: String,
    val thumbnail: ThumbnailXNewEb,
    val updatedAt: String,
    val yt_video_link: String
)

data class ThumbnailXNewEb(
    val alternativeText: String,
    val caption: String,
    val createdAt: String,
    val ext: String,
    val folderPath: String,
    val formats: FormatsXNewEb,
    val hash: String,
    val id: Int,
    val mime: String,
    val name: String,
    val previewUrl: String,
    val provider: String,
    val provider_metadata: String,
    val updatedAt: String,
    val url: String
)

data class FormatsXNewEb(
    val medium: MediumNewEb,
    val small: SmallNewEb,
    val thumbnail: ThumbnailNewEb
)

data class MediumNewEb(
    val ext: String,
    val hash: String,
    val mime: String,
    val name: String,
    val path: String,
    val url: String
)

data class SmallNewEb(
    val ext: String,
    val hash: String,
    val mime: String,
    val name: String,
    val path: String,
    val url: String
)