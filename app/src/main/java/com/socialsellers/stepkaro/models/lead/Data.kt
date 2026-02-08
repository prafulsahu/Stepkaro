package com.socialsellers.stepkaro.models.lead

data class Data(
    val name: String,
    val phone: String,
    val ProductId: String,
    val consumer_note: String?=null,
    val source: String=Lead.Source.APP.value,
    val quantity: Int,
)