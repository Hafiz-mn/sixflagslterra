package com.sixflags.kmp.core.utils

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface GamingReservationHandler {

    val selectedReservationId: StateFlow<Long?>

    suspend fun postSelectedReservationId(id: Long?)
}

internal class DefaultGamingReservationHandler : GamingReservationHandler {

    // Setting a replay of 1 so that any value posted is retained until we have a consumer.
    private val _selectedReservationId = MutableStateFlow<Long?>(null)
    override val selectedReservationId: StateFlow<Long?> = _selectedReservationId.asStateFlow()

    override suspend fun postSelectedReservationId(id: Long?) {
        _selectedReservationId.emit(id)
    }
}
