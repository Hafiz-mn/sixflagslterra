package com.sixflags.kmp.core.test

import com.sixflags.kmp.core.model.WayFindingLocation
import com.sixflags.kmp.core.utils.WayFindingHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeWayFindingHandler(
    private val stream: MutableStateFlow<WayFindingLocation?>,
) : WayFindingHandler {

    override suspend fun startWayFinding(to: WayFindingLocation?) {
        stream.emit(to)
    }

    override fun locations(): StateFlow<WayFindingLocation?> = stream.asStateFlow()
}
