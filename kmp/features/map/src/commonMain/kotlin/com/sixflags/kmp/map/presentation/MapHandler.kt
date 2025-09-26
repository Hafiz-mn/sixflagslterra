package com.sixflags.kmp.map.presentation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal interface MapHandler {
    suspend fun postSelectedCategories(categories: List<Int>)

    fun categories(): StateFlow<List<Int>>
}

internal class Concept3DMapHandler : MapHandler {
    @Suppress("ktlint:standard:backing-property-naming")
    private val _selectedMapCategories = MutableStateFlow<List<Int>>(emptyList())
    private val selectedMapCategories = _selectedMapCategories.asStateFlow()

    override suspend fun postSelectedCategories(categories: List<Int>) {
        _selectedMapCategories.emit(categories)
    }

    override fun categories(): StateFlow<List<Int>> = selectedMapCategories
}
