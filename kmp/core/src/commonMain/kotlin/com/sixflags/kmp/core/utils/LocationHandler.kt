package com.sixflags.kmp.core.utils

import com.sixflags.kmp.core.model.Location
import kotlinx.coroutines.flow.SharedFlow

interface LocationHandler {

    val locationUpdates: SharedFlow<Location>

    suspend fun hasLocationServicesEnabled(): Boolean

    suspend fun hasLocationPermission(): Boolean

    /**
     * Requests the users current location from the devices location manager.
     */
    suspend fun getLastKnownLocation(): Location

    /**
     * Initialises a request to observe the users location changes from the devices location manager.
     * [locationUpdates] should be subscribed to _before_ invoking this function to prevent missed emissions.
     */
    fun startLocationTracking()

    /**
     * Stops any running job of location updates
     */
    fun stopLocationTracking()

    fun getDistanceBetween(startLocation: Location, endLocation: Location): Double

    suspend fun isCloseToLocation(location: Location, radius: Double = IN_PARK_RADIUS): Boolean

    companion object {
        const val IN_PARK_RADIUS = 1609.34 // meters - 1 mile
    }
}
