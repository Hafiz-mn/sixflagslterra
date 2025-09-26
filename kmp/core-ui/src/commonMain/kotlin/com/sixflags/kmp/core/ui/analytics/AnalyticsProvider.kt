package com.sixflags.kmp.core.ui.analytics

import com.sixflags.kmp.core.data.local.SettingsDao
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * A class used to bridge between the platforms and KMM for providing analytics credentials.
 */
object AnalyticsProvider : KoinComponent {

    private val settingsDao: SettingsDao by inject()

    fun getDeviceId(): String = settingsDao.deviceId.orEmpty()

    fun setDeviceId(id: String) {
        settingsDao.deviceId = id
    }
}
