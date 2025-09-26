package com.sixflags.android.passes.utils

import android.app.Activity
import androidx.compose.runtime.staticCompositionLocalOf
import com.google.android.gms.pay.PayClient

class GoogleWalletClient(
    private val client: PayClient,
) {

    fun savePass(request: String, activity: Activity) {
        client.savePasses(request, activity, SAVE_PASS_REQUEST_CODE)
    }

    companion object {
        const val SAVE_PASS_REQUEST_CODE = 1001
    }
}

val LocalGoogleWalletClient = staticCompositionLocalOf<GoogleWalletClient> {
    error("No instance of [GoogleWalletClient] found")
}
