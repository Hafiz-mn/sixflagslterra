package com.sixflags.kmp.core.utils

import com.sixflags.kmp.core.model.Location
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class FakeLocationHandler(
    var hasLocationServices: Boolean = true,
    var permissionEnabled: Boolean = true,
    val currentLocation: Location = awayFromParkLocation,
    locationSink: MutableSharedFlow<Location> = MutableSharedFlow(),
) : LocationHandler {

    override val locationUpdates: SharedFlow<Location> = locationSink.asSharedFlow()

    override suspend fun hasLocationServicesEnabled(): Boolean {
        return hasLocationServices
    }

    override suspend fun hasLocationPermission(): Boolean {
        return permissionEnabled && hasLocationServicesEnabled()
    }

    override suspend fun getLastKnownLocation(): Location {
        if (permissionEnabled) {
            return currentLocation
        } else {
            throw IllegalStateException("Location permissions are not granted")
        }
    }

    override fun startLocationTracking() {}

    override fun stopLocationTracking() {}

    override fun getDistanceBetween(startLocation: Location, endLocation: Location): Double {
        return startLocation.distanceTo(endLocation) * 100
    }

    override suspend fun isCloseToLocation(location: Location, radius: Double): Boolean {
        return when (currentLocation) {
            insideParkLocation -> true
            closeToParkLocation -> true
            awayFromParkLocation -> false
            else -> false
        }
    }

    companion object {
        val insideParkLocation = Location(32.754985, -97.070369)
        val closeToParkLocation = Location(32.735398, -97.085890)
        val awayFromParkLocation = Location(0.0, 0.0)
    }
}

/**
 * Writing a test implementation to prevent the need for mocks or integration tests when
 * running test logic on location.
 */
private fun Location.distanceTo(location: Location): Double {
    val lat1 = latitude
    val lon1 = longitude
    val lat2 = location.latitude
    val lon2 = location.longitude

    val r = EARTH_RADIUS
    val dLat = toRadians(lat2 - lat1)
    val dLon = toRadians(lon2 - lon1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(toRadians(lat1)) * cos(toRadians(lat2)) * sin(dLon / 2) * sin(dLon / 2)
    val c = 2 * asin(sqrt(a))
    return r * c
}

@Suppress("MagicNumber")
private fun toRadians(angle: Double): Double {
    return angle * PI / 180.0
}

private const val EARTH_RADIUS = 6371.00 // Radius in Kilometers default
