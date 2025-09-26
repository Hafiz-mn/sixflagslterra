package com.sixflags.kmp.core.utils

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.location.LocationManager
import android.location.LocationManager.GPS_PROVIDER
import android.location.LocationManager.NETWORK_PROVIDER
import android.os.Build
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationListener
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority.PRIORITY_LOW_POWER
import com.sixflags.kmp.core.data.local.SettingsDao
import com.sixflags.kmp.core.environment.EnvironmentUtils
import com.sixflags.kmp.core.environment.model.Build.DEBUG
import com.sixflags.kmp.core.environment.model.Build.SNAPSHOT
import com.sixflags.kmp.core.model.Location
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import android.location.Location as AndroidLocation

class AndroidLocationHandler(
    private val context: Context,
    private val settingsDao: SettingsDao,
) : LocationHandler {

    private var locationContinuation: CancellableContinuation<Location>? = null
    private val locationRequest = LocationRequest.Builder(
        PRIORITY_LOW_POWER,
        LOCATION_INTERVAL_MILLIS,
    ).setDurationMillis(DEFAULT_LOCATION_REQUEST_DURATION)
        .build()
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    private val locationManager =
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    private val _locationUpdates = MutableSharedFlow<Location>()
    override val locationUpdates: SharedFlow<Location> = _locationUpdates.asSharedFlow()

    private val locationListener = LocationListener { androidLocation ->
        val location = Location(androidLocation.latitude, androidLocation.longitude)
        sendLocationOnContinuation(location)
        _locationUpdates.tryEmit(location)
    }

    override suspend fun hasLocationServicesEnabled(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            locationManager.isLocationEnabled
        } else {
            locationManager.isProviderEnabled(GPS_PROVIDER) ||
                locationManager.isProviderEnabled(NETWORK_PROVIDER)
        }
    }

    override suspend fun hasLocationPermission(): Boolean {
        val permGranted = ContextCompat.checkSelfPermission(
            context,
            ACCESS_COARSE_LOCATION,
        ) == PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
            context,
            ACCESS_FINE_LOCATION,
        ) == PERMISSION_GRANTED
        return permGranted && hasLocationServicesEnabled()
    }

    override suspend fun getLastKnownLocation(): Location {
        // When the build is a SNAPSHOT, if the user has set overridden location properties in the
        // app's developer debug menu, then we should return that override otherwise await for the
        // devices actual location. This allows the QA/Dev team to test app behaviour from different
        // simulated device locations
        return when (EnvironmentUtils.getBuild()) {
            DEBUG, SNAPSHOT -> settingsDao.overrideUserLocation ?: awaitLastKnownLocation()
            else -> awaitLastKnownLocation()
        }
    }

    @SuppressLint("MissingPermission") // Delegating permission handling to the native android app
    override fun startLocationTracking() {
        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationListener,
            Looper.getMainLooper(),
        )
    }

    override fun stopLocationTracking() {
        fusedLocationClient.removeLocationUpdates(locationListener)
    }

    override fun getDistanceBetween(startLocation: Location, endLocation: Location): Double {
        val start = startLocation.toAndroidLocation()
        val end = endLocation.toAndroidLocation()
        return start.distanceTo(end).toDouble()
    }

    override suspend fun isCloseToLocation(location: Location, radius: Double): Boolean {
        return withContext(Dispatchers.IO) {
            if (hasLocationPermission()) {
                val currentLocation = getLastKnownLocation()
                val distanceToPark = getDistanceBetween(location, currentLocation)
                distanceToPark <= radius
            } else {
                false
            }
        }
    }

    @SuppressLint("MissingPermission") // Delegating permission handling to the native android app
    private suspend fun awaitLastKnownLocation(): Location {
        val androidLocation = fusedLocationClient.lastLocation.await()
        return withContext(Dispatchers.IO) {
            if (androidLocation != null) {
                Location(androidLocation.latitude, androidLocation.longitude)
            } else {
                suspendCancellableCoroutine { continuation ->
                    locationContinuation = continuation
                    startLocationTracking()
                }
            }
        }
    }

    private fun sendLocationOnContinuation(location: Location) {
        if (locationContinuation != null) {
            stopLocationTracking()
            locationContinuation!!.resume(location)
            locationContinuation = null
        }
    }
}

private fun Location.toAndroidLocation(): AndroidLocation {
    return AndroidLocation("").apply {
        this.latitude = this@toAndroidLocation.latitude
        this.longitude = this@toAndroidLocation.longitude
    }
}

private const val LOCATION_INTERVAL_MILLIS = 100L // 0.1 second
private const val DEFAULT_LOCATION_REQUEST_DURATION = 5000L // 5 seconds
