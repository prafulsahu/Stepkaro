package com.socialsellers.stepkaro.models.user.notification

data class NotificationItem(
    val id: Int,
    val title: String,
    val type: String,
    val description: String,
    val `data`: String,
    val image: Image?,
    val isRead: Boolean,
    val createdAt: String,
    val updatedAt: String
)