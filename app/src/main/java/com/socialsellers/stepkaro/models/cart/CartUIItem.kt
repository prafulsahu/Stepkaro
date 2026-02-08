package com.socialsellers.stepkaro.models.cart

import com.socialsellers.stepkaro.models.CartItem
import com.socialsellers.stepkaro.models.product.selected.listing.SelectedProductData
import com.socialsellers.stepkaro.models.product.selected.listing.Variant

data class CartUIItem(
    val cartItem: CartItem,
    val product: SelectedProductData,
    val variant: Variant
)

