package com.sixflags.android.sessionManager

import com.quantummetric.instrument.QuantumMetric
import com.quantummetric.instrument.SessionCookieOnChangeListener
import com.sixflags.kmp.core.ui.sessionManager.QMSessionManager
import com.sixflags.kmp.core.ui.sessionManager.model.SessionData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

object AndroidQMSessionManager : QMSessionManager {
    @Suppress("ktlint:standard:backing-property-naming")
    private val _sessionDataFlow = MutableStateFlow(SessionData("", ""))

    private val sessionData: Flow<SessionData>
        get() = _sessionDataFlow

    override fun startSession() {
        QuantumMetric.addSessionCookieOnChangeListener(
            object : SessionCookieOnChangeListener() {
                override fun onChange(
                    sessionId: String?,
                    userId: String?,
                ) {
                    sessionId?.let { sid ->
                        updateSessionData(sid, userId)
                    }
                }
            },
        )
    }

    private fun updateSessionData(sessionId: String, userId: String?) {
        _sessionDataFlow.value = SessionData(sessionId, userId ?: "")
    }

    override fun getQMSession(onSuccess: (SessionData) -> Unit) {
        val coroutineScope = CoroutineScope(Dispatchers.Main)
        coroutineScope.launch {
            sessionData.collect {
                onSuccess(it)
            }
        }
    }
}
