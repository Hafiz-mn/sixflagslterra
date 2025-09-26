package com.sixflags.android.debug

import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.core.content.edit
import com.sixflags.kmp.utils.DevSettings

/**
 * A developer settings activity that should only be enabled in DEBUG | SNAPSHOT builds. The
 * purpose of this activity is for the user to change the build configuration such as mock
 * their location or switch backend environments.
 */
class DevSettingsActivity : ComponentActivity() {

    private val sharedPrefs: SharedPreferences by lazy {
        getSharedPreferences("sixflags-prefs", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val (isEnabled, setIsEnabled) = rememberSaveable {
                mutableStateOf(sharedPrefs.getBoolean(KEY_OVERRIDE_CONFIGURATION, false))
            }
            val (devPark, setDevPark) = remember {
                val userLat = sharedPrefs.getString(KEY_USER_LAT, null)?.toDouble() ?: 0.0
                val userLng = sharedPrefs.getString(KEY_USER_LONG, null)?.toDouble() ?: 0.0
                val park =
                    DevSettings.parks.firstOrNull { it.latitude == userLat && it.longitude == userLng }
                mutableStateOf(park ?: DevSettings.parks.first())
            }
            val (env, setEnv) = rememberSaveable {
                mutableStateOf(sharedPrefs.getString(KEY_ENVIRONMENT, null))
            }
            DevSettingsScreen(
                isEnabled = isEnabled,
                toggleEnabled = { enabled ->
                    setIsEnabled(enabled)
                    sharedPrefs.edit { putBoolean(KEY_OVERRIDE_CONFIGURATION, enabled) }
                },
                devPark = devPark,
                setDevPark = { park ->
                    setDevPark(park)
                    sharedPrefs.edit {
                        putString(KEY_USER_LAT, park.latitude.toString())
                        putString(KEY_USER_LONG, park.longitude.toString())
                    }
                },
                environment = env,
                setEnvironment = { newEnv ->
                    setEnv(newEnv)
                    sharedPrefs.edit { putString(KEY_ENVIRONMENT, newEnv) }
                },
            )
        }
    }
}

private const val KEY_OVERRIDE_CONFIGURATION = "SixFlags:OverrideConfiguration"
private const val KEY_USER_LAT = "SixFlags:OverrideLatitude"
private const val KEY_USER_LONG = "SixFlags:OverrideLongitude"
private const val KEY_ENVIRONMENT = "SixFlags:Environment"
