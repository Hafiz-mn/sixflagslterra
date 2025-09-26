package com.sixflags.android.core.ui

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.MultiplePermissionsState
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.sixflags.android.core.ui.extensions.launchPermissionSettings
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.SystemEvents.LocationApproved
import com.sixflags.kmp.core.ui.analytics.events.SystemEvents.LocationDenied
import com.sixflags.kmp.core.ui.analytics.events.SystemEvents.SettingsRedirect
import org.koin.androidx.compose.get

@OptIn(ExperimentalPermissionsApi::class)
class LocationPermissionState(
    private val context: Context,
    private val permissionRequest: MultiplePermissionsState,
    private val screenName: String,
    private val analyticsHandler: AnalyticsHandler,
) {
    var isGranted: Boolean = false
    var hasBeenRequested: Boolean = false

    /**
     * If the permission has not yet been requested or denied, will launch an android system
     * permission request. Otherwise will launch an intent to app settings to let the user
     * enable the permission manually.
     */
    @OptIn(ExperimentalPermissionsApi::class)
    fun launchRequest() {
        if (hasBeenRequested && !isGranted) {
            analyticsHandler.logEvent(SettingsRedirect(screen = screenName))
            context.launchPermissionSettings()
        } else {
            permissionRequest.launchMultiplePermissionRequest()
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun rememberLocationPermissionState(
    screenName: String,
    analyticsHandler: AnalyticsHandler = get(),
    onPermissionResult: (Map<String, Boolean>) -> Unit = {},
): State<LocationPermissionState> {
    val context = LocalContext.current
    var hasRequested by rememberSaveable { mutableStateOf(false) }

    val permState = rememberMultiplePermissionsState(
        permissions = listOf(ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION),
    ) {
        when (it.values.any { true }) {
            true -> analyticsHandler.logEvent(LocationApproved)
            false -> analyticsHandler.logEvent(LocationDenied)
        }
        hasRequested = true
        onPermissionResult(it)
    }

    val internalState = remember {
        derivedStateOf { LocationPermissionState(context, permState, screenName, analyticsHandler) }
    }
    with(internalState.value) {
        hasBeenRequested = hasRequested
        isGranted = permState.permissions.any { it.status.isGranted }
    }
    return internalState
}
