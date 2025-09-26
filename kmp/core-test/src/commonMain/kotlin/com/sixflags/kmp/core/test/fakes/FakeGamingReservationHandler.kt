package com.sixflags.kmp.core.test.fakes

import com.sixflags.kmp.core.utils.GamingReservationHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeGamingReservationHandler : GamingReservationHandler {

    private val _selectedReservationId = MutableStateFlow<Long?>(null)
    override val selectedReservationId: StateFlow<Long?> = _selectedReservationId.asStateFlow()

    override suspend fun postSelectedReservationId(id: Long?) {
        _selectedReservationId.emit(id)
    }
}
