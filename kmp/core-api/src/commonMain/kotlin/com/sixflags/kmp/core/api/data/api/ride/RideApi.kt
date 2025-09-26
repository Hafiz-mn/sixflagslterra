package com.sixflags.kmp.core.api.data.api.ride

import com.sixflags.kmp.core.api.data.api.core.Endpoints.parkRides
import com.sixflags.kmp.core.api.data.api.core.Endpoints.rideById
import com.sixflags.kmp.core.api.data.api.core.execute
import com.sixflags.kmp.core.api.data.api.core.get
import com.sixflags.kmp.core.api.data.api.core.model.ApiResult
import com.sixflags.kmp.core.api.data.api.ride.model.RideApiModel
import com.sixflags.kmp.core.api.data.api.ride.model.RidesApiModel
import io.ktor.client.HttpClient

interface RideApi {

    suspend fun fetchRides(parkId: Int): ApiResult<RidesApiModel>

    suspend fun fetchRide(rideId: Int): ApiResult<RideApiModel>
}

internal class DefaultRideApi(
    private val client: HttpClient,
) : RideApi {

    override suspend fun fetchRides(parkId: Int): ApiResult<RidesApiModel> {
        return client.execute {
            get(endpoint = parkRides(parkId = parkId))
        }
    }

    override suspend fun fetchRide(rideId: Int): ApiResult<RideApiModel> {
        return client.execute {
            get(endpoint = rideById(rideId = rideId))
        }
    }
}
