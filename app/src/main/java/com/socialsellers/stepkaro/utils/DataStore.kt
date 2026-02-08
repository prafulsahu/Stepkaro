package com.socialsellers.stepkaro.utils

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.google.gson.Gson
import com.socialsellers.stepkaro.models.CartItem
import com.socialsellers.stepkaro.models.CartList
import com.socialsellers.stepkaro.models.UserInfoStore
import com.socialsellers.stepkaro.models.auth.AuthResponseDatum
import com.socialsellers.stepkaro.models.product.one.coupon.Coupon
import com.socialsellers.stepkaro.models.user.UserInfoX

class DataStore(val context: Context) {

    private val TAG = "DATASTORE"

    //Book
    private val userBook = "USER_DATA"

    //Keys
    private val jwt = "jwt"
    private val id = "id"
    private val username = "username"
    private val email = "email"
    private val confirmed = "confirmed"
    private val blocked = "blocked"

    private val wishList = "wishList"

    private val cartListNew = "cartListNew"

    private val searchHistory = "searchHistory"

    private val isBrandUpdated = "isBrandUpdated"

    private fun getSharedPref(): SharedPreferences {
        return context.getSharedPreferences(userBook, Context.MODE_PRIVATE)
    }

    fun setUserData(response: AuthResponseDatum): Boolean {
        try {
            val user = response.user
            val editor = getSharedPref().edit()
            Log.d(TAG, "setUserData: $response")
            editor.apply {
                putString(jwt, response.jwt)
                putInt(id, user.id)
                putString(username, user.name)
                putString(email, user.email)
                putBoolean(confirmed, user.confirmed)
                putBoolean(blocked, false)
                apply()
            }
            return true

        } catch (e: Exception) {
            e.printStackTrace()
            MyUtils.toastError(context, "${e.message}")
            return false
        }

    }
    fun updateCartQuantity(variantId: Int, newQuantity: Int): Boolean {
        try {
            val ref = getSharedPref()
            val cartJSON = ref.getString(cartListNew, null)
            val cartList = Gson().fromJson(cartJSON, CartList::class.java)

            cartList.data.forEach { item ->
                if (item.variantId == variantId) {
                    item.quantity = newQuantity
                }
            }

            val editor = ref.edit()
            editor.apply {
                putString(cartListNew, Gson().toJson(cartList))
                apply()
            }

            return true
        } catch (ex: Exception) {
            ex.printStackTrace()
            return false
        }
    }


    fun setUserData(user: UserInfoX): Boolean {
        try {
            val editor = getSharedPref().edit()
            editor.apply {
                putInt(id, user.id)
                putString(username, user.name)
                putString(email, user.email)
                putBoolean(confirmed, user.confirmed)
                putBoolean(blocked, false)
                apply()
            }
            return true

        } catch (e: Exception) {
            e.printStackTrace()
            MyUtils.toastError(context, "${e.message}")
            return false
        }

    }

    fun getUserData(): UserInfoStore {
        val ref = getSharedPref()

        return UserInfoStore(
            jwt = ref.getString(jwt, null),
            id = ref.getInt(id, 0),
            username = ref.getString(username, null),
            email = ref.getString(email, null),
            confirmed = ref.getBoolean(confirmed, false),
            blocked = ref.getBoolean(blocked, false),
        )
    }

    fun getUserToken(): String {
        return "Bearer " + getSharedPref().getString(jwt, null)
    }

    fun addToWishList(id: Int): Boolean {
        try {
            //GET FIRST
            val ref = getSharedPref()
            val listString = ref.getString(wishList, null)
            val arrayJSON = if (listString != null) {
                var array = Gson().fromJson(listString, Array<Int>::class.java)
                array += id
                Gson().toJson(array)


            } else {
                Gson().toJson(arrayOf(id))
            }

            Log.d(TAG, "addToWishList: $arrayJSON")

            val editor = getSharedPref().edit()
            editor.apply {
                putString(wishList, arrayJSON)
                apply()
            }
            return true

        } catch (e: Exception) {
            e.printStackTrace()
            MyUtils.toastError(context, "${e.message}")
            return false
        }
    }

    fun removeFromWishList(id: Int): Boolean {
        try {
            //GET FIRST
            val ref = getSharedPref()
            val listString = ref.getString(wishList, null)
            val arrayJSON = if (listString != null) {

                var array = Gson().fromJson(listString, Array<Int>::class.java)
                val temp = array.toMutableList()
                temp.remove(id)
                Gson().toJson(temp.toIntArray())

            } else {
                return false
            }


            Log.d(TAG, "removeFromWishList: $arrayJSON")

            val editor = getSharedPref().edit()
            editor.apply {
                putString(wishList, arrayJSON)
                apply()
            }
            return true

        } catch (e: Exception) {
            e.printStackTrace()
            MyUtils.toastError(context, "${e.message}")
            return false
        }
    }


    fun getWishList(): Array<Int>? {
        val ref = getSharedPref()
        val list = ref.getString(wishList, null)
        return Gson().fromJson(list, Array<Int>::class.java)
    }

    fun getCartListNew(): CartList? {
        val ref = getSharedPref()
        val list = ref.getString(cartListNew, null)
        return Gson().fromJson(list, CartList::class.java)
    }


    fun removeCoupon(variantId: Int): Boolean {
        try {
            val ref = getSharedPref()
            val editor = ref.edit()
            val prevCartList = ref.getString(cartListNew, null)

            if (prevCartList != null) {
                val dataList = Gson().fromJson(prevCartList, CartList::class.java)
                dataList.data.forEach {
                    if (it.variantId == variantId) {
                        it.selectedCoupon = null
                        editor.apply {
                            putString(cartListNew, Gson().toJson(dataList))
                            apply()
                        }
                        return true
                    }
                }

            }
        } catch (ex: Exception) {
            return false
        }
        return false
    }

    fun applyCoupon(variantId: Int, coupon: Coupon): Boolean {
        try {
            val ref = getSharedPref()
            val editor = ref.edit()
            val prevCartList = ref.getString(cartListNew, null)

            if (prevCartList != null) {
                val dataList = Gson().fromJson(prevCartList, CartList::class.java)
                dataList.data.forEach {
                    if (it.variantId == variantId) {
                        it.selectedCoupon = coupon
                        editor.apply {
                            putString(cartListNew, Gson().toJson(dataList))
                            apply()
                        }
                        return true
                    }
                }

            }

        } catch (ex: Exception) {
            return false
        }
        return true
    }

    fun addToCart(variantId: Int, qty: Int, resellingPrice: Double, note: String): Boolean {
        try {
            Log.d("Datastore", "addToCart: $resellingPrice")
            val ref = getSharedPref()
            val editor = ref.edit()
            val prevCartList = ref.getString(cartListNew, null)

            if (prevCartList != null) {
                val dataList = Gson().fromJson(prevCartList, CartList::class.java)
                dataList.data.forEach {
                    if (it.variantId == variantId) {
                        it.quantity = qty
                        it.resellingPrice = resellingPrice
                        it.note = note

                        editor.apply {
                            putString(cartListNew, Gson().toJson(dataList))
                            apply()
                        }

                        return true
                    }
                }
                val cartItem = CartItem(variantId, qty, resellingPrice, note)
                dataList.data.add(cartItem)
                editor.apply {
                    putString(cartListNew, Gson().toJson(dataList))
                    apply()
                }

            } else {
                val item = CartItem(variantId, qty, resellingPrice, note)
                val list = CartList(mutableListOf(item))
                editor.apply {
                    putString(cartListNew, Gson().toJson(list))
                    apply()
                }
            }
            return true
        } catch (ex: Exception) {
            ex.printStackTrace()
            return false
        }
    }

    fun removeFromCart(vID: Int): Boolean {
        try {
            val ref = getSharedPref()
            val cartJSON = ref.getString(cartListNew, null)
            val cartList = Gson().fromJson(cartJSON, CartList::class.java)

            var variantToRemove: CartItem? = null
            cartList.data.forEach {
                if (it.variantId == vID) {
                    variantToRemove = it
                }
            }

            cartList.data.remove(variantToRemove)

            val editor = ref.edit()
            editor.apply {
                putString(cartListNew, Gson().toJson(cartList))
                apply()
            }

            return true
        } catch (ex: Exception) {
            ex.printStackTrace()
            return false
        }
    }

    fun deleteCart(): Boolean {
        return try {
            val ref = getSharedPref()
            val editor = ref.edit()
            editor.apply {
                putString(cartListNew, null)
                apply()
            }
            true
        } catch (ex: Exception) {
            ex.printStackTrace()
            false
        }
    }

    fun isBrandUpdated(): Boolean {
        val ref = getSharedPref()
        return ref.getBoolean(isBrandUpdated, false)
    }

    fun setIsBrandUpdated(status: Boolean): Boolean {
        return try {
            val ref = getSharedPref()
            val editor = ref.edit()
            editor.apply {
                putBoolean(isBrandUpdated, status)
                apply()
            }
            true
        } catch (ex: Exception) {
            ex.printStackTrace()
            false
        }
    }

    fun getSearchHistory(): List<String>? {
        val ref = getSharedPref()
        val listString = ref.getString(searchHistory, null)
        if (!listString.isNullOrEmpty()) {
            return Gson().fromJson(
                listString,
                SearchList::class.java
            ).data
        }
        return null
    }

    fun setSearchHistory(key: String) {
        try {
            val ref = getSharedPref()
            val listString = ref.getString(searchHistory, null)
            var list: SearchList

            if (listString.isNullOrEmpty()) {
                list = SearchList(data = mutableListOf(key))
            } else {
                list = Gson().fromJson(listString, SearchList::class.java)
                if (list.data.contains(key))
                    list.data.remove(key)
                list.data.add(0, key)

                if (list.data.size > 20)
                    list.data =
                        list.data.filterIndexed { index, value -> index < 20 }.toMutableList()
            }

            val json = Gson().toJson(list)
            val editor = ref.edit()
            editor.apply {
                putString(searchHistory, json)
                apply()
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    fun deleteSearchHistory(key: String): Boolean {
        try {
            val ref = getSharedPref()
            val listString = ref.getString(searchHistory, null)
            val list: SearchList

            if (listString != null) {
                list = Gson().fromJson(listString, SearchList::class.java)
                if (list.data.contains(key)) {
                    list.data.remove(key)
                    val json = Gson().toJson(list)

                    val editor = ref.edit()
                    editor.apply {
                        putString(searchHistory, json)
                        apply()
                    }
                    return true
                }
            }

            return false
        } catch (ex: Exception) {
            ex.printStackTrace()
            return false
        }
    }

    fun deleteStorage(): Boolean {
        return try {
            val ref = getSharedPref()
            ref.edit().clear().commit()
        } catch (ex: Exception) {
            false
        }
    }

    inner class SearchList(var data: MutableList<String>)
}