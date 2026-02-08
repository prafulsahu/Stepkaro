package com.socialsellers.stepkaro.models

import com.socialsellers.stepkaro.models.stories.StoriesProduct

data class Reel(
    val reelUrl: String, val products: List<StoriesProduct>
)