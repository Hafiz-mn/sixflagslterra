package com.sixflags.kmp.core.ui.presentation

interface SavedStateWrapper {

    fun <T> setValue(key: String, value: T)

    fun <T> getValue(key: String): T?
}
