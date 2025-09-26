package com.sixflags.kmp.utils

import com.russhwolf.settings.Settings

internal actual fun clearKeychainOnInstall(
    unsecureSettings: Settings,
    secureSettings: Settings,
) = Unit // No operation required on android.
