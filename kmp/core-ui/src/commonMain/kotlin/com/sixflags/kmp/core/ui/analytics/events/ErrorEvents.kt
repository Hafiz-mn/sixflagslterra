package com.sixflags.kmp.core.ui.analytics.events

import com.sixflags.kmp.core.ui.analytics.AnalyticsProvider
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.ID
import com.sixflags.kmp.core.ui.analytics.events.ErrorKeys.ERROR
import com.sixflags.kmp.core.ui.analytics.events.ErrorKeys.ERROR_CODE
import com.sixflags.kmp.core.ui.analytics.events.ErrorKeys.ERROR_MESSAGE
import com.sixflags.kmp.core.ui.analytics.events.ErrorKeys.ERROR_TYPE
import com.sixflags.kmp.core.ui.analytics.events.model.ErrorType

sealed class ErrorEvents {

    data class Error(
        val errorType: ErrorType,
        val errorCode: Int,
        val errorMessage: String,
    ) : AnalyticsEvent {
        override val key: String = ERROR
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            ERROR_TYPE to errorType.toString(),
            ERROR_CODE to errorCode.toString(),
            ERROR_MESSAGE to errorMessage,
        )
    }
}

private object ErrorKeys {
    const val ERROR = "app_error"

    const val ERROR_TYPE = "error_type"
    const val ERROR_CODE = "error_code"
    const val ERROR_MESSAGE = "error_msg"
}
