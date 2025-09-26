package com.sixflags.kmp.core.ui.presentation

class IosSavedStateWrapper : SavedStateWrapper {

    override fun <T> setValue(key: String, value: T) {
        // No-op
        // iOS has no use for storing a saved state
    }

    override fun <T> getValue(key: String): T? {
        // No-op
        // We return null as iOS won't ever need this value
        return null
    }
}
