package com.socialsellers.stepkaro.models.user

import com.socialsellers.stepkaro.models.order.listing.UploadImagesModal
import com.socialsellers.stepkaro.models.user.notification.NotificationItem

data class UserInfo(
    val blocked: Boolean,
    val confirmed: Boolean,
    val createdAt: String,
    val email: String,
    val id: Int,
    val phone: String?,
    val name: String?,
    val avatar: UploadImagesModal?,
    val businessLogo: UploadImagesModal?,
    val businessName: String?,
    val transactions: List<TransactionItem>?,
    val notifications: List<NotificationItem>?,
    val subscription: SubscriptionInfo?,
    val provider: String,
    val updatedAt: String,
    val username: String,
    val wallet_balance: Double,
    val wallets: List<WalletItem>?,
)