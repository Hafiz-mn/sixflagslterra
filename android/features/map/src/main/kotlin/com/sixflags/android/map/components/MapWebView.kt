package com.sixflags.android.map.components

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.GeolocationPermissions
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.sixflags.android.core.ui.rememberLocationPermissionState
import com.sixflags.kmp.core.ui.presentation.map.UiConstants.MARKER_ID_REGEX

@SuppressLint("ClickableViewAccessibility", "SetJavaScriptEnabled")
@Composable
fun MapWebView(
    modifier: Modifier = Modifier,
    url: String,
    jsToInject: String = "",
    markerTapped: (urlWithMarkerId: String) -> Unit = {},
    shouldExitWayFinding: Boolean,
    updateUrl: (String) -> Unit,
) {
    var locationOrigin by rememberSaveable { mutableStateOf<String?>(null) }
    var locationCallback by rememberSaveable { mutableStateOf<GeolocationPermissions.Callback?>(null) }
    val locationPermState by rememberLocationPermissionState(
        screenName = SCREEN_NAME,
    ) {
        // Safe double bangs as `locationOrigin` and `locationCallback` should not be null here.
        locationCallback!!.invoke(locationOrigin!!, true, false)
    }
    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                )
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        if (jsToInject.isNotEmpty()) loadUrl(jsToInject)
                        super.onPageFinished(view, url)
                    }

                    override fun doUpdateVisitedHistory(
                        view: WebView?,
                        url: String?,
                        isReload: Boolean,
                    ) {
                        // On every web client history update, we check to
                        // see if we have a Marker ID in the page's URL.
                        val currentUrl = url.orEmpty()
                        updateUrl(currentUrl)
                        if (hasMarkerId(currentUrl)) {
                            // If yes, we fire a callback
                            markerTapped(currentUrl)
                        }
                        super.doUpdateVisitedHistory(view, url, isReload)
                    }
                }
                webChromeClient = object : WebChromeClient() {
                    override fun onGeolocationPermissionsShowPrompt(
                        origin: String?,
                        callback: GeolocationPermissions.Callback?,
                    ) {
                        if (locationPermState.isGranted) {
                            callback?.invoke(origin, true, false)
                        } else {
                            locationOrigin = origin
                            locationCallback = callback
                            locationPermState.launchRequest()
                        }
                    }
                }
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
            }
        },
        update = { webView ->
            webView.loadUrl(url)
            if (shouldExitWayFinding) {
                webView.evaluateJavascript(EXIT_WAY_FINDING_JS, null)
            }
        },
    )
}

private fun hasMarkerId(url: String): Boolean {
    return MARKER_ID_REGEX.containsMatchIn(url)
}

private const val EXIT_WAY_FINDING_JS =
    """document.getElementById("turn-by-turn").getElementsByClassName("close-button")[0].click();"""

private const val SCREEN_NAME = "Map Screen"
