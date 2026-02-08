package com.socialsellers.stepkaro.activity.profile

import android.app.Application
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.socialsellers.stepkaro.models.user.bankdetails.BankDetails
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.toastError
import com.socialsellers.stepkaro.workers.BankDetailsWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch


class BankDetailsVM(private val app: Application) : AndroidViewModel(app) {

    private var _bankDetailsData: MutableStateFlow<List<BankDetails>> =
        MutableStateFlow(emptyList())
    val bankDetailsData: StateFlow<List<BankDetails>> = _bankDetailsData

    fun fetchBankDetailsList() {
        val token = DataStore(app.applicationContext).getUserToken()
        viewModelScope.launch {
            _bankDetailsData.value = BankDetailsWorker(token).getBankDetailsList() ?: emptyList()
        }
    }

    fun addBankDetails(
        bankName: String?,
        accountNumber: String?,
        ifsc: String?,
        upiId: String?,
        dialog: AlertDialog
    ) {
        viewModelScope.launch {
            val req = BankDetails(bankName, accountNumber, ifsc, upiId)
            val addBankDetails = BankDetailsWorker(DataStore(app.applicationContext).getUserToken())
                .addBankDetails(req)
            if (addBankDetails != null) {
                dialog.dismiss()
                fetchBankDetailsList()
            } else {
                app.toastError("Something went wrong.Try again")
            }
        }
    }


    fun updateBankDetails(
        bankName: String?,
        accountNumber: String?,
        ifsc: String?,
        upiId: String?,
        dialog: AlertDialog,
        id: String
    ) {
        viewModelScope.launch {
            val r = BankDetails(bankName, accountNumber, ifsc, upiId)
            val updateBankDetails =
                BankDetailsWorker(DataStore(app.applicationContext).getUserToken())
                    .updateBankDetails(r, id)
            if (updateBankDetails != null) {
                dialog.dismiss()
                fetchBankDetailsList()
            } else {
                app.toastError("Something went wrong.Try again")
            }
        }
    }

    fun deleteBankDetails(bankDetails: BankDetails) {
        viewModelScope.launch {
            bankDetails.id?.let {
                BankDetailsWorker(DataStore(app).getUserToken()).delete(it)
            } ?: app.toastError("Something went wrong.Try again")
            fetchBankDetailsList()
        }
    }


}