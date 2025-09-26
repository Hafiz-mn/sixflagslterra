package com.sixflags.kmp.core.util

import com.sixflags.kmp.core.domain.ride.model.RideType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface RideFilterHandler {
    suspend fun selectRideType(rideType: RideType?)

    fun selectedRideType(): StateFlow<RideType?>
}

internal class DefaultRideFilterHandler : RideFilterHandler {
    @Suppress("ktlint:standard:backing-property-naming")
    private val _rideTypeFlow = MutableStateFlow<RideType?>(null)

    override suspend fun selectRideType(rideType: RideType?) {
        _rideTypeFlow.emit(rideType)
    }

    override fun selectedRideType(): StateFlow<RideType?> {
        return _rideTypeFlow.asStateFlow()
    }
}
