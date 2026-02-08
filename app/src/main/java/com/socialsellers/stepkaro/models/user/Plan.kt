package com.socialsellers.stepkaro.models.user

import com.socialsellers.stepkaro.models.order.listing.UploadImagesModal
import com.socialsellers.stepkaro.models.plan.AttributesX
import com.socialsellers.stepkaro.models.plan.Data
import com.socialsellers.stepkaro.models.plan.PlanAttributes
import com.socialsellers.stepkaro.models.plan.PlansItem
import com.socialsellers.stepkaro.models.plan.Thumbnail

data class Plan(
    val cod_allowed: Boolean,
    val days: Int,
    val validity: Int,
    val id: Int,
    val isActive: Boolean,
    val name: String,
    val premiumPricing: Boolean,
    val prepaid_allowed: Boolean,
    val price: Int,
    val quantity: Int,
    val thumbnail: UploadImagesModal
) {
    fun toPlanItem(): PlanAttributes {
        return PlanAttributes(
            id = id,
            cod_allowed = cod_allowed,
            createdAt = "", // You need to provide the createdAt value here
            days = days,
            description = "", // You need to provide the description value here
            isActive = isActive,
            name = name,
            premium_pricing = premiumPricing,
            prepaid_allowed = prepaid_allowed,
            price = price.toDouble(), // Convert Int to Double if needed
            quantity = quantity,
            updatedAt = "", // You need to provide the updatedAt value here
            thumbnail = Thumbnail(
                Data(
                    AttributesX(url = thumbnail.url),
                    id = (thumbnail.id.toIntOrNull() ?: 0)
                )
            ),
            validity = validity
        )
    }
}

fun Plan.toPlanItem(): PlansItem {
    return PlansItem(
        id = id,
        planAttributes = PlanAttributes(
            cod_allowed = cod_allowed,
            createdAt = "", // You need to provide the createdAt value here
            days = days,
            description = "", // You need to provide the description value here
            isActive = isActive,
            name = name,
            premium_pricing = premiumPricing,
            prepaid_allowed = prepaid_allowed,
            price = price.toDouble(), // Convert Int to Double if needed
            quantity = quantity,
            updatedAt = "", // You need to provide the updatedAt value here
            thumbnail = Thumbnail(
                Data(
                    AttributesX(url = thumbnail.url),
                    id = (thumbnail.id.toIntOrNull() ?: 0)
                )
            ),
            validity = validity
        ),
    )
}