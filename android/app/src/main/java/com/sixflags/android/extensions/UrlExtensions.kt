package com.sixflags.android.extensions

import android.net.Uri

private const val NO_HEADERS_PARAM = "noheaders"
private const val HTTPS_SCHEME = "https"

fun String.sanitiseUrl(): String {
    val incomingUri = Uri.parse(this)
    val hasNoHeadersParam = incomingUri.queryParameterNames.contains(NO_HEADERS_PARAM)
    val outgoingUri = if (hasNoHeadersParam) {
        incomingUri.buildUpon()
            .scheme(HTTPS_SCHEME)
            .build()
    } else {
        incomingUri.buildUpon()
            .scheme(HTTPS_SCHEME)
            .appendQueryParameter(NO_HEADERS_PARAM, "")
            .build()
    }
    return outgoingUri.toString()
}
