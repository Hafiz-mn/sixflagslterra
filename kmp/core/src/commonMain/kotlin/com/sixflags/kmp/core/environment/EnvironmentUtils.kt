package com.sixflags.kmp.core.environment

import com.sixflags.kmp.core.SixFlagsBuildConfig.BASE_URL_PROD
import com.sixflags.kmp.core.SixFlagsBuildConfig.BASE_URL_QA
import com.sixflags.kmp.core.SixFlagsBuildConfig.BUILD_CONFIGURATION
import com.sixflags.kmp.core.SixFlagsBuildConfig.CLIENT_ID_PROD
import com.sixflags.kmp.core.SixFlagsBuildConfig.CLIENT_ID_QA
import com.sixflags.kmp.core.SixFlagsBuildConfig.CLIENT_SECRET_PROD
import com.sixflags.kmp.core.SixFlagsBuildConfig.CLIENT_SECRET_QA
import com.sixflags.kmp.core.data.EnvironmentChangeListener
import com.sixflags.kmp.core.data.local.SettingsDao
import com.sixflags.kmp.core.environment.model.ApiEnvironment
import com.sixflags.kmp.core.environment.model.ApiEnvironment.PROD
import com.sixflags.kmp.core.environment.model.ApiEnvironment.QA
import com.sixflags.kmp.core.environment.model.Build
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

object EnvironmentUtils : KoinComponent {

    private val settingsDao: SettingsDao by inject()
    private val environmentListeners: List<EnvironmentChangeListener> = getKoin().getAll()

    fun getBaseUrl(): String {
        return when (getEnvironment()) {
            QA -> BASE_URL_QA
            PROD -> BASE_URL_PROD
        }
    }

    fun getAuthorizationToken(): String {
        return when (getEnvironment()) {
            QA -> "$CLIENT_ID_QA:$CLIENT_SECRET_QA"
            PROD -> "$CLIENT_ID_PROD:$CLIENT_SECRET_PROD"
        }
    }

    fun getBuild(): Build = Build.values().first { it.key == BUILD_CONFIGURATION }

    /**
     * @return the [ApiEnvironment] for this application build type, or the overridden [ApiEnvironment]
     *         set in the developer settings.
     */
    private fun getEnvironment(): ApiEnvironment {
        val appBuild = getBuild()
        val currentEnvKey = settingsDao.currentOverrideEnvironmentKey
        val overrideEnvKey = settingsDao.overrideEnvironmentKey
        // Check if the current env is different from the new override value, if so clear
        // all app tokens and update the current env. This ensures to clear tokens when
        // a test user switches between QA and PROD environments, preventing any unusual
        // behaviour on the API with invalid tokens.
        if (overrideEnvKey != currentEnvKey) {
            settingsDao.currentOverrideEnvironmentKey = overrideEnvKey
            environmentListeners.forEach(EnvironmentChangeListener::onEnvironmentChange)
        }
        return if (settingsDao.shouldOverrideConfig) {
            ApiEnvironment.values().firstOrNull { it.key == overrideEnvKey } ?: appBuild.defaultEnv
        } else {
            appBuild.defaultEnv
        }
    }
}
