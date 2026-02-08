package com.socialsellers.stepkaro.models

import com.google.gson.annotations.SerializedName

data class WhatsAppGroupResponse(
    @SerializedName("data") val groups: List<WhatsAppGroup>,
    @SerializedName("meta") val meta: MetaData
)

data class WhatsAppGroup(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("url") val url: String,
//    @SerializedName("createdAt") val createdAt: String,
//    @SerializedName("updatedAt") val updatedAt: String
)

data class MetaData(
    @SerializedName("pagination") val pagination: Pagination
)

data class Pagination(
    @SerializedName("page") val page: Int,
    @SerializedName("pageSize") val pageSize: Int,
    @SerializedName("pageCount") val pageCount: Int,
    @SerializedName("total") val total: Int
)
