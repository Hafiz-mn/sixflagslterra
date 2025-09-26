package com.sixflags.kmp.core.test.fakes

import com.sixflags.kmp.core.utils.AnalyticsBridge

class FakeAnalyticsBridge : AnalyticsBridge {

    override fun onApiError(code: Int, message: String) {
        // Left blank as fake class
    }

    override fun onParkSelected(parkAbbreviation: String) {
        // Left blank as fake class
    }
}
