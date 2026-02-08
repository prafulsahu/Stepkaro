package com.socialsellers.stepkaro.activity.profile

import android.util.Log
import androidx.lifecycle.ViewModel
import com.socialsellers.stepkaro.models.transactions.TransactionsData
import com.socialsellers.stepkaro.utils.api_call_helper.ApiState
import com.socialsellers.stepkaro.workers.WalletWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class TransactionsVM:ViewModel() {

    private var _txnList: MutableStateFlow<List<TransactionsData>?> = MutableStateFlow(null)
    val txnList: StateFlow<List<TransactionsData>?> = _txnList

    suspend fun getTxnList(token:String){
        val res = WalletWorker().getTransactions(token)
        when (res) {
            is ApiState.Success -> {
                _txnList.value = res.data?.data
            }

            is ApiState.Failure -> {
                _txnList.value = null
                Log.d("WalletVM", "getWalletInfo: ${res.errorMessage}")
            }

            else -> {
            }
        }
    }

}