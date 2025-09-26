package com.sixflags.kmp.core.ui.presentation

import androidx.lifecycle.SavedStateHandle

class AndroidSavedStateWrapper(
    private val savedStateHandle: SavedStateHandle,
) : SavedStateWrapper {

    override fun <T> setValue(key: String, value: T) {
        savedStateHandle[key] = value
    }
    override fun <T> getValue(key: String): T? {
        return savedStateHandle[key]
    }

    companion object {
        const val KEY_SELECTED_PARK = "selectedPark"
    }
}
