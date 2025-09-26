package com.sixflags.kmp.core.ui.utils

interface RemoteConfigHelper {

    fun isAppUpdateRequired(): Boolean
    fun shouldParkUseNewWalletFeature(currentParkId: Int? = -1): Boolean

    companion object {
        const val CONFIG_FETCH_INTERVAL_DEBUG = 10L
        const val CONFIG_FETCH_INTERVAL = 3600L
        const val KEY_MIN_VERSION_ANDROID = "minVersionAndroid"
        const val KEY_MIN_VERSION_IOS = "minVersionIos"
        const val NEW_WALLET = "newWallet"
        const val KEY_FIREBASE_MIGRATED_PARK = "migratedPark"
    }
}
