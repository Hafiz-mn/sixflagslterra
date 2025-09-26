package com.sixflags.kmp.core.data.local

import com.russhwolf.settings.Settings
import com.sixflags.kmp.core.data.delegates.BooleanPreferenceDelegate
import com.sixflags.kmp.core.data.delegates.StringPreferenceDelegate
import com.sixflags.kmp.core.model.Location

class SettingsDao(
    private val settings: Settings,
) {

    var deviceId: String? by StringPreferenceDelegate(settings, KEY_DEVICE_ID)
    var hasOnboarded: Boolean by BooleanPreferenceDelegate(settings, KEY_ONBOARDING_COMPLETE)

    // region debug overrides
    var shouldOverrideConfig: Boolean by BooleanPreferenceDelegate(
        settings = settings,
        key = KEY_OVERRIDE_CONFIGURATION,
    )

    /**
     * Quantum Metric Session ID
     */
    var quantumMetricSID: String? by StringPreferenceDelegate(
        settings = settings,
        key = KEY_QUANTUM_METRIC_SID,
    )

    /**
     * Quantum Metric User ID
     */
    var quantumMetricUID: String? by StringPreferenceDelegate(
        settings = settings,
        key = KEY_QUANTUM_METRIC_UID,
    )

    /**
     * The ApiEnvironment that was last used to make an API request.
     */
    var currentOverrideEnvironmentKey: String? by StringPreferenceDelegate(
        settings = settings,
        key = KEY_CURRENT_ENV,
    )

    /**
     * The latest ApiEnvironment that _should_ be used. Will be different from [currentOverrideEnvironmentKey]
     * if the environment has been changed in the settings and an API request has not yet been made.
     */
    var overrideEnvironmentKey: String? by StringPreferenceDelegate(
        settings = settings,
        key = KEY_ENVIRONMENT,
    )

    /**
     * Returns the Location set in the apps developer debug menu, if this has been enabled
     * and an override has been set. Otherwise will return null.
     */
    val overrideUserLocation: Location?
        get() {
            val userLat = settings.getStringOrNull(KEY_USER_LAT)?.toDouble()
            val userLong = settings.getStringOrNull(KEY_USER_LONG)?.toDouble()
            return if (shouldOverrideConfig && userLat != null && userLong != null) {
                Location(userLat, userLong)
            } else {
                null
            }
        }
    // endregion

    var viewedParkIds by StringPreferenceDelegate(
        settings = settings,
        key = KEY_VIEWED_PARK_IDS,
    )

    companion object {
        const val KEY_DEVICE_ID = "SixFlags:DeviceId"
        const val KEY_ONBOARDING_COMPLETE = "SixFlags:OnboardingComplete"
        const val KEY_VIEWED_PARK_IDS = "viewedParkIds"

        const val KEY_USER_LAT = "SixFlags:OverrideLatitude"
        const val KEY_USER_LONG = "SixFlags:OverrideLongitude"
        private const val KEY_OVERRIDE_CONFIGURATION = "SixFlags:OverrideConfiguration"

        private const val KEY_ENVIRONMENT = "SixFlags:Environment"
        private const val KEY_CURRENT_ENV = "SixFlags:CurrentEnvironment"
        private const val KEY_QUANTUM_METRIC_SID = "SixFlags:QuantumMetricSID"
        private const val KEY_QUANTUM_METRIC_UID = "SixFlags:QuantumMetricUID"
    }
}
