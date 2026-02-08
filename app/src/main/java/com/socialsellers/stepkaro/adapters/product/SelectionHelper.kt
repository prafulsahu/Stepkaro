package com.socialsellers.stepkaro.adapters.product

import androidx.lifecycle.LifecycleCoroutineScope
import com.socialsellers.stepkaro.models.product.all.ProductListItem
import com.socialsellers.stepkaro.workers.ProductWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SelectionHelperForProduct(val lifecycleScope: LifecycleCoroutineScope) {

    var _isSelectionMode: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isSelectionMode: StateFlow<Boolean> = _isSelectionMode

    var _isListChanged: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isListChanged: StateFlow<Boolean> = _isListChanged

    var selectedItems: MutableList<ProductListItem> = mutableListOf()


    fun changeSelection(item: ProductListItem?, position: Int, notifyItemChanged: (Int) -> Unit) {
        lifecycleScope.launch {
            item?.id?.let {
                item?.description = ProductWorker().getProductDescription(it) ?: ""
            }
        }
        if (selectedItems.contains(item)) selectedItems.remove(item)
        else selectedItems.add(item!!)
        _isListChanged.value = true
        if (selectedItems.isNullOrEmpty()) _isSelectionMode.value = false
        notifyItemChanged(position)
    }
}