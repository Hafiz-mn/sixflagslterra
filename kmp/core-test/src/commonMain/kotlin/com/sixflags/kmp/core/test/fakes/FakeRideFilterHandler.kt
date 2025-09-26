package com.sixflags.kmp.core.test.fakes

import com.sixflags.kmp.core.domain.ride.model.RideType
import com.sixflags.kmp.core.util.RideFilterHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeRideFilterHandler(
    private val stream: MutableStateFlow<RideType?>,
) : RideFilterHandler {
    override suspend fun selectRideType(rideType: RideType?) {
        stream.emit(rideType)
    }

    override fun selectedRideType(): StateFlow<RideType?> = stream.asStateFlow()
}
