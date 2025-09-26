package com.sixflags.kmp.core

import android.content.Context
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings

/**
 * Factory for creating a standard SharedPreferences object on Android
 */
internal class SettingsFactory(private val context: Context) : Settings.Factory {

    override fun create(name: String?): Settings {
        return SharedPreferencesSettings(
            delegate = context.getSharedPreferences(name, Context.MODE_PRIVATE),
            commit = true,
        )
    }
}
