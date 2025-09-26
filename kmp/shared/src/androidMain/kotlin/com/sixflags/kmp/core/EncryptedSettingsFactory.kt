package com.sixflags.kmp.core

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV
import androidx.security.crypto.EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
import androidx.security.crypto.MasterKey
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings

/**
 * Factory for creating an encrypted SharedPreferences object on Android
 */
internal class EncryptedSettingsFactory(private val context: Context) : Settings.Factory {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .setUserAuthenticationRequired(false)
        .build()

    override fun create(name: String?): Settings = SharedPreferencesSettings(
        delegate = EncryptedSharedPreferences.create(
            context,
            // Safe use of double bang as we will always be providing a name when `create()` is invoked.
            name!!,
            masterKey,
            AES256_SIV,
            AES256_GCM,
        ),
        commit = true,
    )
}
