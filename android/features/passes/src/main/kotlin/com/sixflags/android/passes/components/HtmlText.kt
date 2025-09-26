package com.sixflags.android.passes.components

import android.content.Context
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.sixflags.android.core.ui.extensions.launchUrl

@Composable
fun HtmlTextView(
    htmlText: String,
    modifier: Modifier,
) {
    Box {
        AndroidView(
            modifier = modifier,
            factory = { context ->
                WebView(context).apply {
                    webViewClient = CustomWebViewClient(context)
                    isVerticalScrollBarEnabled = false
                    isHorizontalScrollBarEnabled = false
                    settings.cacheMode = WebSettings.LOAD_NO_CACHE
                    settings.displayZoomControls = false
                    loadDataWithBaseURL(null, htmlText, "text/html", "utf-8", null)
                }
            },
        )
    }
}

class CustomWebViewClient(val context: Context) : WebViewClient() {
    override fun shouldOverrideUrlLoading(
        view: WebView?,
        request: WebResourceRequest?,
    ): Boolean {
        val url = request?.url.toString()
        if (url.startsWith("http://") || url.startsWith("https://")) {
            context.launchUrl(url)
            return true
        }
        return super.shouldOverrideUrlLoading(view, request)
    }
}
