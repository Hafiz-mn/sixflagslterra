package com.sixflags.kmp.core.utils

import com.sixflags.kmp.core.model.WayFindingLocation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface WayFindingHandler {
    suspend fun startWayFinding(to: WayFindingLocation?)

    fun locations(): StateFlow<WayFindingLocation?>
}

internal class Concept3DWayFindingHandler : WayFindingHandler {
    @Suppress("ktlint:standard:backing-property-naming")
    private val _wayFindingFlow = MutableStateFlow<WayFindingLocation?>(null)

    override suspend fun startWayFinding(to: WayFindingLocation?) {
        _wayFindingFlow.emit(to)
    }

    override fun locations(): StateFlow<WayFindingLocation?> = _wayFindingFlow.asStateFlow()
}
