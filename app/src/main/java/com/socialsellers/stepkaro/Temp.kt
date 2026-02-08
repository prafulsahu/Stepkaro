package com.socialsellers.stepkaro

import com.socialsellers.stepkaro.models.global.GlobalResponse
import com.socialsellers.stepkaro.models.global_brand.GlobalBrand
import com.socialsellers.stepkaro.models.store_setting.StoreSettingResponse
import com.socialsellers.stepkaro.models.user.UserInfoX
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object Temp {

    var token: String = ""
    var _isLoginCompleted: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isLoginCompleted: StateFlow<Boolean> = _isLoginCompleted

    var userInfoGlobal: UserInfoX? = null

    var brandInfo: GlobalBrand? = null

    var storeSettings: StoreSettingResponse? = null

    var globalData: GlobalResponse? = null


}