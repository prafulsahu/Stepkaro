package com.socialsellers.stepkaro.models

import com.socialsellers.stepkaro.models.product.all.Meta

data class MyEnquiresListModal(
    val `data`: List<DataMyEnquires>,
    val meta: Meta
)

data class DataMyEnquires(
    val id:Int,
    val quantity:Int,
    val createdAt:String,
    val consumer_note:String,
    val product:ProductMyEnquires
)

data class ProductMyEnquires(
    val name:String,
    val thumbnail:ThumbnailMyEnquires
)

data class ThumbnailMyEnquires(
    val url:String,
    val formats:FormatsMyEnquires
)

data class FormatsMyEnquires(
    val thumbnail:ThumbnailMyEnquiresNew
)

data class ThumbnailMyEnquiresNew(
    val url:String
)