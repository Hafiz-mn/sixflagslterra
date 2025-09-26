package com.sixflags.android.core.ui.extensions

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.content.ContextCompat
import com.sixflags.android.core.ui.R

fun Context.launchPermissionSettings() {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        data = Uri.fromParts("package", packageName, null)
    }
    startActivity(intent)
}

/**
 * Launches a Custom Tab Intent with the provided [url]
 */
fun Context.launchUrl(url: String) {
    val toolbarColor = ContextCompat.getColor(this, R.color.colorPrimary)
    val colors = CustomTabColorSchemeParams.Builder()
        .setToolbarColor(toolbarColor)
        .build()
    val intentBuilder = CustomTabsIntent.Builder()
        .setDefaultColorSchemeParams(colors)
        .setUrlBarHidingEnabled(true)
        .setShowTitle(false)
        .build()
    intentBuilder.launchUrl(this, Uri.parse(url))
}
