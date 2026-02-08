package com.socialsellers.stepkaro.frags

import androidx.lifecycle.ViewModel
import com.socialsellers.stepkaro.models.product.all.ProductListItem
import com.socialsellers.stepkaro.workers.ProductWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class WishListVM : ViewModel() {

    private var _wishListData: MutableStateFlow<List<ProductListItem>?> = MutableStateFlow(null)
    val wishListData: StateFlow<List<ProductListItem>?> = _wishListData

    suspend fun getWishList(wishListedIDs: List<Int>) {
        /*_wishListData.value = ProductWorker()
            .getSelectedVariants(wishListedIDs.map { it.toString() })*/
        _wishListData.value = ProductWorker().getSelected(wishListedIDs)
    }
}
