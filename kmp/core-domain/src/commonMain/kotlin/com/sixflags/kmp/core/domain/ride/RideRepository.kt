package com.sixflags.kmp.core.domain.ride

import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.domain.ride.model.Ride
import com.sixflags.kmp.core.domain.ride.model.RidePreview

interface RideRepository {

    suspend fun getRides(
        parkId: Int,
        filterSeasonalRides: Boolean = false,
    ): RepositoryResult<List<RidePreview>>

    suspend fun getFeaturedRides(
        parkId: Int,
        maxLimit: Int,
        filterSeasonalRides: Boolean = false,
    ): RepositoryResult<List<RidePreview>>

    suspend fun getRideById(rideId: Int): RepositoryResult<Ride>
}
