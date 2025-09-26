package com.sixflags.kmp.core.ui.sessionManager

import com.sixflags.kmp.core.ui.sessionManager.model.SessionData

interface QMSessionManager {
    fun startSession()

    fun getQMSession(onSuccess: (SessionData) -> Unit)
}
