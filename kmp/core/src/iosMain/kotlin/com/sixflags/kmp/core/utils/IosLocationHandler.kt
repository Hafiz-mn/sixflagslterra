package com.sixflags.kmp.core.utils

import com.sixflags.kmp.core.data.local.SettingsDao
import com.sixflags.kmp.core.environment.EnvironmentUtils
import com.sixflags.kmp.core.environment.model.Build.DEBUG
import com.sixflags.kmp.core.environment.model.Build.SNAPSHOT
import com.sixflags.kmp.core.model.Location
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import platform.CoreLocation.CLAuthorizationStatus
import platform.CoreLocation.CLLocation
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.kCLAuthorizationStatusAuthorized
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.Foundation.NSError
import platform.darwin.NSObject
import kotlin.coroutines.resume

class IosLocationHandler : LocationHandler, KoinComponent {

    private val dispatcherProvider: DispatcherProvider by inject()
    private val settingsDao: SettingsDao by inject()
    private val locationManager = CLLocationManager()
    private val locationContinuations: MutableList<CancellableContinuation<Location>> = mutableListOf()
    private val _locationUpdates = MutableSharedFlow<Location>()
    override val locationUpdates: SharedFlow<Location> = _locationUpdates.asSharedFlow()

    @OptIn(ExperimentalForeignApi::class)
    private val locationDelegate = object : NSObject(), CLLocationManagerDelegateProtocol {
        override fun locationManager(
            manager: CLLocationManager,
            didUpdateLocations: List<*>,
        ) {
            val currentLocation = didUpdateLocations.filterIsInstance<CLLocation>().firstOrNull()
            currentLocation?.coordinate()?.useContents {
                val location = Location(latitude, longitude)
                if (locationContinuations.isNotEmpty()) {
                    stopLocationTracking()
                    locationContinuations.forEach { continuation ->
                        continuation.resume(location)
                    }
                    locationContinuations.clear()
                } else {
                    _locationUpdates.tryEmit(location)
                }
            }
        }

        override fun locationManager(manager: CLLocationManager, didFailWithError: NSError) {
            stopLocationTracking()
            // val exception = IllegalStateException(didFailWithError.localizedFailureReason)
            locationContinuations.forEach { continuation ->
                // TODO: Instead make the continuation accept a nullable value and in the case
                //      of error return null.
                continuation.resume(Location(0.0, 0.0))
            }
            locationContinuations.clear()
        }
    }

    init {
        locationManager.delegate = locationDelegate
    }

    override suspend fun hasLocationServicesEnabled(): Boolean {
        return withContext(dispatcherProvider.io()) { locationManager.locationServicesEnabled() }
    }

    override suspend fun hasLocationPermission(): Boolean {
        return withContext(dispatcherProvider.io()) {
            hasLocationServicesEnabled() && locationManager.authorizationStatus().isAuthorized()
        }
    }

    override suspend fun getLastKnownLocation(): Location {
        // When the build is a SNAPSHOT, if the user has set overridden location properties in the
        // apps developer debug menu, then we should return that override otherwise await for the
        // devices actual location. This allows the QA/Dev team to test app behaviour from different
        // simulated device locations
        return when (EnvironmentUtils.getBuild()) {
            DEBUG, SNAPSHOT -> settingsDao.overrideUserLocation ?: awaitLastKnownLocation()
            else -> awaitLastKnownLocation()
        }
    }

    override fun startLocationTracking() {
        locationManager.startUpdatingLocation()
    }

    override fun stopLocationTracking() {
        locationManager.stopUpdatingLocation()
    }

    override fun getDistanceBetween(startLocation: Location, endLocation: Location): Double {
        val start = startLocation.toClLocation()
        val end = endLocation.toClLocation()
        return start.distanceFromLocation(end)
    }

    override suspend fun isCloseToLocation(location: Location, radius: Double): Boolean {
        return if (hasLocationPermission()) {
            val currentLocation = getLastKnownLocation()
            val distanceToPark = getDistanceBetween(location, currentLocation)
            distanceToPark <= radius
        } else {
            false
        }
    }

    private suspend fun awaitLastKnownLocation() = suspendCancellableCoroutine { continuation ->
        locationContinuations.add(continuation)
        startLocationTracking()
    }
}

private fun Location.toClLocation(): CLLocation = CLLocation(latitude, longitude)

private fun CLAuthorizationStatus.isAuthorized() =
    this == kCLAuthorizationStatusAuthorizedAlways ||
        this == kCLAuthorizationStatusAuthorizedWhenInUse ||
        this == kCLAuthorizationStatusAuthorized
