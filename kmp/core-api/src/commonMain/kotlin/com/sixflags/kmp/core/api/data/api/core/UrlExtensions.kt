package com.sixflags.kmp.core.api.data.api.core

import io.ktor.http.URLBuilder
import io.ktor.http.URLProtocol

private const val NO_HEADERS_PARAM = "noheaders"
private const val HIDE_HEADER_PARAM = "hideHeader"
private const val HIDE_FOOTER_PARAM = "hideFooter"
private const val QM_SID = "QTM_SID"
private const val QM_UID = "QTM_UID"

fun String.sanitiseUrl() = URLBuilder(
    if (startsWith(URLProtocol.HTTP.name)) {
        this
    } else {
        "${URLProtocol.HTTPS.name}://$this"
    },
).apply {
    parameters.append(NO_HEADERS_PARAM, "")
}.buildString()

fun String.sanitiseCalendarUrl() = URLBuilder(
    if (startsWith(URLProtocol.HTTP.name)) {
        this
    } else {
        "${URLProtocol.HTTPS.name}://$this"
    },
).apply {
    parameters.append(HIDE_HEADER_PARAM, "")
    parameters.append(HIDE_FOOTER_PARAM, "")
}.buildString()

fun addTrackingParams(
    url: String?,
    qmSID: String,
    qmUID: String,
): String {
    return when {
        qmSID.isNotEmpty() && qmUID.isNotEmpty() -> {
            url?.let {
                val builder = URLBuilder(url)
                builder.parameters.apply {
                    if (!contains(QM_SID)) {
                        append(QM_SID, qmSID)
                    }
                    if (!contains(QM_UID)) {
                        append(QM_UID, qmUID)
                    }
                }
                builder.buildString()
            }.orEmpty()
        }
        else -> url.orEmpty()
    }
}
