package com.sixflags.kmp.core.api.data.api.core

import com.sixflags.kmp.core.utils.AnalyticsBridge
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.plugin
import io.ktor.client.statement.bodyAsText

class AnalyticsInterceptor internal constructor(
    private val client: HttpClient,
    private val analyticsBridge: AnalyticsBridge,
) {

    fun install() {
        client.plugin(HttpSend).intercept { request ->
            val originalCall = execute(request)
            val responseCode = originalCall.response.status.value
            if (responseCode in 400..599) {
                analyticsBridge.onApiError(
                    code = responseCode,
                    message = originalCall.response.bodyAsText(),
                )
                execute(request)
            } else {
                originalCall
            }
        }
    }
}
