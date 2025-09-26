package com.sixflags.kmp.map.fakes

import com.sixflags.kmp.map.presentation.MapHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FakeMapHandler(
    private val stream: MutableStateFlow<List<Int>>,
) : MapHandler {

    override suspend fun postSelectedCategories(categories: List<Int>) {
        stream.emit(categories)
    }

    override fun categories(): StateFlow<List<Int>> = stream
}
