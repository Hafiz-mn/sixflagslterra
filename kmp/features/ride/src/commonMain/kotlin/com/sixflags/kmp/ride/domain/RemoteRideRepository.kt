package com.sixflags.kmp.ride.domain

import com.sixflags.kmp.core.api.data.api.core.model.asRepositoryResult
import com.sixflags.kmp.core.api.data.api.ride.RideApi
import com.sixflags.kmp.core.api.data.api.ride.model.RideApiModel
import com.sixflags.kmp.core.api.data.api.ride.model.RidesApiModel
import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.api.domain.flatMap
import com.sixflags.kmp.core.domain.ride.RideRepository
import com.sixflags.kmp.core.domain.ride.model.Ride
import com.sixflags.kmp.core.domain.ride.model.RidePreview
import com.sixflags.kmp.core.domain.ride.model.RideStatus
import com.sixflags.kmp.core.utils.DispatcherProvider
import kotlinx.coroutines.withContext

internal class RemoteRideRepository(
    private val rideApi: RideApi,
    private val dispatcherProvider: DispatcherProvider,
    private val mapper: RideRepositoryMapper,
) : RideRepository {

    override suspend fun getRides(
        parkId: Int,
        filterSeasonalRides: Boolean,
    ): RepositoryResult<List<RidePreview>> {
        return fetchRides(parkId = parkId).flatMap { apiModel ->
            apiModel.rides.filter { !filterSeasonalRides || !it.isSeasonalRide() }
        }.flatMap(mapper::mapRides).flatMap { rides ->
            val openRides = rides.filter { it.status == RideStatus.OPEN }.sortedBy { it.name }
            val closedRides = rides.filter { it.status != RideStatus.OPEN }.sortedBy { it.name }
            openRides + closedRides
        }
    }

    override suspend fun getFeaturedRides(
        parkId: Int,
        maxLimit: Int,
        filterSeasonalRides: Boolean,
    ): RepositoryResult<List<RidePreview>> {
        return fetchRides(parkId = parkId)
            .flatMap { apiModel ->
                val hasFeatured = apiModel.rides.any { it.isFeatured }
                apiModel.rides
                    .filter { !filterSeasonalRides || !it.isSeasonalRide() }
                    // If we have featured rides filter them by featured, otherwise take them all
                    .filter { if (hasFeatured) it.isFeatured else true }
                    .take(maxLimit)
                    .map(mapper::mapRide)
            }
    }

    private suspend fun fetchRides(parkId: Int): RepositoryResult<RidesApiModel> {
        return withContext(dispatcherProvider.io()) {
            rideApi.fetchRides(parkId = parkId).asRepositoryResult()
        }
    }

    override suspend fun getRideById(rideId: Int): RepositoryResult<Ride> {
        return fetchRideById(rideId).flatMap(mapper::mapRideDetails)
    }

    private suspend fun fetchRideById(rideId: Int): RepositoryResult<RideApiModel> {
        return withContext(dispatcherProvider.io()) {
            rideApi.fetchRide(rideId).asRepositoryResult()
        }
    }
}
