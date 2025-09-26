package com.sixflags.android.utils

import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfigSettings
import com.sixflags.android.BuildConfig
import com.sixflags.kmp.core.ui.utils.RemoteConfigHelper
import com.sixflags.kmp.core.ui.utils.RemoteConfigHelper.Companion.CONFIG_FETCH_INTERVAL
import com.sixflags.kmp.core.ui.utils.RemoteConfigHelper.Companion.CONFIG_FETCH_INTERVAL_DEBUG
import com.sixflags.kmp.core.ui.utils.RemoteConfigHelper.Companion.KEY_MIN_VERSION_ANDROID
import com.sixflags.kmp.core.ui.utils.RemoteConfigHelper.Companion.NEW_WALLET
import org.json.JSONException
import org.json.JSONObject

class AndroidRemoteConfigHelper : RemoteConfigHelper {

    private val remoteConfig: FirebaseRemoteConfig = Firebase.remoteConfig

    init {
        val configSettings = remoteConfigSettings {
            minimumFetchIntervalInSeconds =
                if (BuildConfig.DEBUG) CONFIG_FETCH_INTERVAL_DEBUG else CONFIG_FETCH_INTERVAL
        }
        remoteConfig.setConfigSettingsAsync(configSettings)
        remoteConfig.fetchAndActivate()
    }

    override fun isAppUpdateRequired(): Boolean {
        return currentBuildNumber() < minRequiredBuildNumber()
    }

    override fun shouldParkUseNewWalletFeature(currentParkId: Int?): Boolean {
        val newWalletParkJson = getNewWalletPark().asString()
        return try {
            val jsonObject = JSONObject(newWalletParkJson)
            val migratedParkArray =
                jsonObject.getJSONArray(RemoteConfigHelper.KEY_FIREBASE_MIGRATED_PARK)
            for (i in 0 until migratedParkArray.length()) {
                if (migratedParkArray.getInt(i) == currentParkId) {
                    return true
                }
            }
            false
        } catch (e: JSONException) {
            e.stackTraceToString()
            false
        }
    }

    private fun currentBuildNumber() = BuildConfig.VERSION_CODE

    private fun minRequiredBuildNumber() = remoteConfig.getDouble(KEY_MIN_VERSION_ANDROID)

    private fun getNewWalletPark() = remoteConfig.getValue(NEW_WALLET)
}
