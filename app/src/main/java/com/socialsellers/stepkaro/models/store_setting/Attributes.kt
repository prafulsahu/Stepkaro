package com.socialsellers.stepkaro.models.store_setting

data class Attributes(
    val bg_color: String,
    val button_color: String,
    val createdAt: String,
    val is_pricing_enabled: Boolean,
    val is_cart_enabled: Boolean,
    val is_wallet_enabled: Boolean,
    val primary_color: String,
    val secondary_color: String,
    val store_inactive_message: String,
    val store_maintenance_message: String,
    val store_type: String,
    val text_color: String,
    val updatedAt: String,
    val product_list_span_mobile: Int? = 3,
)