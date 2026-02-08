package com.socialsellers.stepkaro.activity.globals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialsellers.stepkaro.models.collection.SingleCollectionResponse
import com.socialsellers.stepkaro.workers.CollectionWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CollectionVM() : ViewModel() {

    private var _collectionList: MutableStateFlow<SingleCollectionResponse?> =
        MutableStateFlow(null)
    val collectionList: StateFlow<SingleCollectionResponse?> = _collectionList

    private var _collectionStaticList: MutableStateFlow<com.socialsellers.stepkaro.models.collection_static.CollectionResponse?> =
        MutableStateFlow(null)
    val collectionStaticList: StateFlow<com.socialsellers.stepkaro.models.collection_static.CollectionResponse?> =
        _collectionStaticList

    fun getCollection(id: Int?) {
        viewModelScope.launch {
            _collectionList.value = CollectionWorker().getCollection(id.toString())
        }
    }


    suspend fun getOneStaticCollection(id: Int) {
        _collectionStaticList.value = CollectionWorker().getOneStaticCollection(id)

    }


}