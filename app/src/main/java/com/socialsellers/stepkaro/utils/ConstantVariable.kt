package com.socialsellers.stepkaro.utils

import java.text.SimpleDateFormat
import java.util.Locale

object ConstantVariable {
    // SharedPreferences constant
    const val cartScreenClose = "cartScreenClose"
    const val cartScreenRefresh = "cartScreenRefresh"
    const val hideReturnRequestBTN = "hideReturnRequestBTN"
    const val LIST_LIMIT_30 = 30
    const val LIST_LIMIT_HOME_PRODUCT = 20

    val dateFormaterServer = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ENGLISH)
    val shiprocketDateFormaterServer = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH)
    val shiprocketDateFormaterConvert = SimpleDateFormat("d MMM yyyy, h:mm a", Locale.ENGLISH)
}