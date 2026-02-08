package com.socialsellers.stepkaro.utils

import android.content.pm.PackageManager

object PermissionsUtils {
    const val REQUEST_CODE_ASK_PERMISSIONS = 1
    const val REQUEST_CODE_ASK_MULTIPLE_PERMISSIONS = 2

    // For check permissions
    fun areAllPermissionsGranted(grantResults: IntArray): Boolean {
        for (i in grantResults.indices) {
            if (grantResults[i] == PackageManager.PERMISSION_DENIED) {
                return false
            }
        }
        return true
    }
}