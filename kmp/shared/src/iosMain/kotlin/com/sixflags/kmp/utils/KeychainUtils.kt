package com.sixflags.kmp.utils

import com.russhwolf.settings.Settings

/***
 * Keychain behaviour is slightly different on iOS, where the keychain settings are persisted
 * across device installs. Here we check if these have been cleared on first install, and if not
 * clear them then persist a local setting to remember this during this app instance install.
 */
internal actual fun clearKeychainOnInstall(
    unsecureSettings: Settings,
    secureSettings: Settings,
) {
    if (!unsecureSettings.getBoolean(KEYCHAIN_CLEARED, false)) {
        unsecureSettings.putBoolean(KEYCHAIN_CLEARED, true)
        secureSettings.clear()
    }
}

private const val KEYCHAIN_CLEARED = "Sixflags:keychain_cleared"
