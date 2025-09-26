package com.sixflags.kmp.core.ui.sessionManager

import com.sixflags.kmp.core.ui.sessionManager.model.SessionData

class FakeQMSessionManager : QMSessionManager {
    override fun startSession() {
    }

    override fun getQMSession(onSuccess: (SessionData) -> Unit) {
        onSuccess(SessionData("123", userId = "123"))
    }
}
