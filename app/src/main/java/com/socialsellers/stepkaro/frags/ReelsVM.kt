package com.socialsellers.stepkaro.frags

import androidx.lifecycle.ViewModel
import com.socialsellers.stepkaro.models.stories.Stories
import com.socialsellers.stepkaro.workers.StoriesWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ReelsVM : ViewModel() {
    private val _reels = MutableStateFlow<Stories?>(null)
    val reels: StateFlow<Stories?> = _reels

    suspend fun getReels(token: String) {
        val res = StoriesWorker().getStories(token = token)
        _reels.value = res
    }
}