package com.sixflags.kmp.core.ui.utils

class FakeRemoteConfigHelper(private val updateRequired: Boolean = false) : RemoteConfigHelper {

    override fun isAppUpdateRequired(): Boolean = updateRequired
    override fun shouldParkUseNewWalletFeature(currentParkId: Int?): Boolean {
        return false
    }
}
