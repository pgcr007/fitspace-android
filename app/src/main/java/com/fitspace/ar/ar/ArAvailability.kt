package com.fitspace.ar.ar

import android.app.Activity
import android.content.Context
import com.google.ar.core.ArCoreApk

sealed class ArCheckResult {
    object Supported : ArCheckResult()
    object NeedsInstallOrUpdate : ArCheckResult()
    object Unsupported : ArCheckResult()
    object Unknown : ArCheckResult()
}

object ArAvailability {

    fun check(context: Context): ArCheckResult {
        return when (ArCoreApk.getInstance().checkAvailability(context)) {
            ArCoreApk.Availability.SUPPORTED_INSTALLED -> ArCheckResult.Supported
            ArCoreApk.Availability.SUPPORTED_APK_TOO_OLD,
            ArCoreApk.Availability.SUPPORTED_NOT_INSTALLED -> ArCheckResult.NeedsInstallOrUpdate
            ArCoreApk.Availability.UNSUPPORTED_DEVICE_NOT_CAPABLE -> ArCheckResult.Unsupported
            else -> ArCheckResult.Unknown
        }
    }

    /** Call from an Activity when result is NeedsInstallOrUpdate to trigger the
     *  Play Services for AR install/update prompt. */
    fun requestInstall(activity: Activity, userRequestedInstall: Boolean) {
        ArCoreApk.getInstance().requestInstall(activity, userRequestedInstall)
    }
}