package com.socialsellers.stepkaro.activity.profile

import androidx.lifecycle.ViewModel
import com.socialsellers.stepkaro.models.tutorials.TutorialItem
import com.socialsellers.stepkaro.workers.TutorialWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class TutorialVM : ViewModel() {

    private var _tutorialList: MutableStateFlow<List<TutorialItem>> = MutableStateFlow(listOf())
    val tutorialList: StateFlow<List<TutorialItem>> = _tutorialList

    suspend fun getTutorials(token:String){
        val res = TutorialWorker(token).getList()
        if (res != null){
        _tutorialList.value = res.data
        }
    }

    fun refreshList() {
        _tutorialList.value = listOf()
    }

}