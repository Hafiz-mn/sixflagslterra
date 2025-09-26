package com.sixflags.android.extensions

import android.content.Context
import com.google.android.gms.common.ConnectionResult.SUCCESS
import com.google.android.gms.common.GoogleApiAvailability

fun Context.isPlayServicesEnabled(): Boolean {
    val googlePlayServiceStatus =
        GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(this)

    return googlePlayServiceStatus == SUCCESS
}
