package com.socialsellers.stepkaro.activity.profile

import androidx.lifecycle.ViewModel
import com.socialsellers.stepkaro.models.address.get.AddressGetResponse
import com.socialsellers.stepkaro.workers.AddressWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AddressVM:ViewModel() {

    private var _addressData: MutableStateFlow<AddressGetResponse?> = MutableStateFlow(null)
    val addressData: StateFlow<AddressGetResponse?> = _addressData

     suspend fun getAddressList(token:String, uid:Int) {

            _addressData.value = AddressWorker(token).getAddressList(uid)

    }


}