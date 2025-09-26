package com.sixflags.android.core.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.view.ViewGroup
import android.webkit.GeolocationPermissions
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.ColorSecondary
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXSmall
import com.sixflags.android.core.ui.theme.Dimens.ToolbarHeightCollapsed
import com.sixflags.kmp.utils.UiTags.Common.BACK_BUTTON

@SuppressLint("ClickableViewAccessibility", "SetJavaScriptEnabled")
@Composable
fun SixFlagsWebView(
    modifier: Modifier = Modifier,
    url: String,
    isFullScreen: Boolean = false,
    navigateBack: () -> Unit,
) {
    val context = LocalContext.current
    val webView = remember {
        WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )
            webViewClient = WebViewClient()
            settings.javaScriptEnabled = true
            settings.setGeolocationEnabled(true)
            settings.domStorageEnabled = true
            settings.userAgentString = "MyAppWebView"
        }
    }

    // This will hold the PermissionRequest object when a permission is requested
    // We use a mutable state to allow it to be updated from within the WebChromeClient
    var currentPermissionRequest: PermissionRequest? = remember { null }

    val requestPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { isGranted: Boolean ->
        currentPermissionRequest?.let { request ->
            if (isGranted) {
                request.grant(request.resources)
            } else {
                request.deny()
            }
            currentPermissionRequest = null // Clear the request after handling
        }
    }

    Column(
        modifier = modifier.then(
            if (isFullScreen) Modifier else Modifier.navigationBarsPadding(),
        ),
    ) {
        if (isFullScreen.not()) {
            Toolbar(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ColorSecondary)
                    .statusBarsPadding()
                    .padding(
                        start = SpacingXXSmall,
                        end = SpacingLarge,
                    ),
                navigateBack = navigateBack,
            )
        }
        AndroidView(
            modifier = modifier,
            factory = {
                webView.apply {
                    webChromeClient = object : WebChromeClient() {
                        override fun onGeolocationPermissionsShowPrompt(
                            origin: String?,
                            callback: GeolocationPermissions.Callback?,
                        ) {
                            callback?.invoke(origin, true, false)
                        }

                        override fun onPermissionRequest(request: PermissionRequest) {
                            // Check if the requested permission is camera
                            val requestedResources = request.resources
                            if (requestedResources.contains(PermissionRequest.RESOURCE_VIDEO_CAPTURE) ||
                                requestedResources.contains(
                                    PermissionRequest.RESOURCE_AUDIO_CAPTURE,
                                )
                            ) {
                                when {
                                    ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.CAMERA,
                                    ) == PackageManager.PERMISSION_GRANTED -> {
                                        // Permission already granted, grant it to the WebView
                                        request.grant(requestedResources)
                                    }

                                    else -> {
                                        // Permission not granted, request it from the user
                                        // Store the request to grant/deny later
                                        currentPermissionRequest = request
                                        requestPermissionLauncher.launch(Manifest.permission.CAMERA)
                                    }
                                }
                            } else {
                                // For other permission types, deny by default or handle as needed
                                request.deny()
                            }
                        }
                    }
                    loadUrl(url)
                }
            },
            update = {
                // You can add upd webView ->
                it.loadUrl(url)
            },
        )
    }
}

@Composable
private fun Toolbar(
    modifier: Modifier = Modifier,
    navigateBack: () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(ToolbarHeightCollapsed),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundedIconButton(
            modifier = Modifier.tag(BACK_BUTTON),
            backgroundColor = White,
            iconRes = R.drawable.ic_back,
            iconTint = ColorPrimary,
            onClick = navigateBack,
        )
    }
}
