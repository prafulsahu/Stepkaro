package com.socialsellers.stepkaro.models.collection_static

class AllCollectionResponse (
    val `data`: List<Datum>
)

data class Datum(
    val createdAt: String?,
    val tag: String?,
    val updatedAt: String?,
    val name: String?,
    val id: Int?,
    val thumbnail: CollectionThumb,
)

data class CollectionThumb(
    val url: String?
)