package com.sixflags.kmp.core.utils

import com.sixflags.kmp.core.utils.Platform.ANDROID

actual object PlatformUtils {
    actual fun getPlatform(): Platform = ANDROID
}
