package com.sixflags.kmp.core.utils

interface AnalyticsBridge {

    fun onApiError(code: Int, message: String)

    fun onParkSelected(parkAbbreviation: String)
}
