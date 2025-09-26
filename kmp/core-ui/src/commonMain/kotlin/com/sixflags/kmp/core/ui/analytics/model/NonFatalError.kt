package com.sixflags.kmp.core.ui.analytics.model

sealed class NonFatalError(
    open val domain: String,
    open val code: Int,
    open val properties: Map<String, String>,
    open val log: String?,
) {

    class DiningCreditsError(
        apiRequest: String,
        apiCode: Int,
        error: String?,
    ) : NonFatalError(
        domain = "dining-credits",
        code = apiCode,
        properties = mapOf("error" to error.orEmpty()),
        log = apiRequest,
    )
}
