package com.socialsellers.stepkaro.models.order.multi


data class MultiOrderReq(
    val consumer: Consumer,
    val variants: MutableList<Product>,
    var AddressId: Int?=null,
    val payment_mode: String,
    var screenshotId:Int?=null,
    var verificationId:Int?=null,
    var amount : Int? = null
)