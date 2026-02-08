package com.socialsellers.stepkaro.models.stories

data class StoriesData(
    val ThumbialId: Any,
    val VideoId: Int,
    val videoUrl:String,
    val createdAt: String,
    val id: Int,
    val products: List<StoriesProduct>,
    val thumbnail: Any,
    val updatedAt: String,
    val video: Video
)