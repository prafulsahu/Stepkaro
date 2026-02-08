package com.socialsellers.stepkaro.models.order.multi

data class Consumer(
    var email: String?=null,
    var name: String?=null,
    var phone: String?=null,
    var gst_number:String?=null,
    val isResellerOrder: Boolean,
)