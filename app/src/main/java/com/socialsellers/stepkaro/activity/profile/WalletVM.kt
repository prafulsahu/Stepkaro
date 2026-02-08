package com.socialsellers.stepkaro.activity.profile

import android.util.Log
import androidx.lifecycle.ViewModel
import com.socialsellers.stepkaro.models.global.GlobalResponse
import com.socialsellers.stepkaro.models.transactions.TransactionsData
import com.socialsellers.stepkaro.models.user.UserInfoX
import com.socialsellers.stepkaro.utils.api_call_helper.ApiState
import com.socialsellers.stepkaro.workers.GlobalWorker
import com.socialsellers.stepkaro.workers.UserWorker
import com.socialsellers.stepkaro.workers.WalletWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class WalletVM : ViewModel() {

    private val worker = WalletWorker()

    private var _userInfo: MutableStateFlow<UserInfoX?> = MutableStateFlow(null)
    val userInfo: StateFlow<UserInfoX?> = _userInfo

    private var _walletInfo: MutableStateFlow<List<TransactionsData>?> = MutableStateFlow(null)
    val walletInfo: StateFlow<List<TransactionsData>?> = _walletInfo

    private var _globalInfo: MutableStateFlow<GlobalResponse?> = MutableStateFlow(null)
    val globalInfo: StateFlow<GlobalResponse?> = _globalInfo

    suspend fun getWalletInfo(token: String) {
        val result = UserWorker(token).getUserInfo()
        if (result != null) {
            _userInfo.value = result
        }
        val data = GlobalWorker(token).getGlobalData()
        if (data != null) {
            _globalInfo.value = data
        }
        val transactions = worker.getTransactions(token)
        when (transactions) {
            is ApiState.Success -> {
                _walletInfo.value = transactions.data?.data
            }

            is ApiState.Failure -> {
                _walletInfo.value = null
                Log.d("WalletVM", "getWalletInfo: ${transactions.errorMessage}")
            }

            else -> {
            }
        }


    }


    suspend fun getTransactions() {

    }


}