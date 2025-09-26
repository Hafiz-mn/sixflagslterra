package com.sixflags.kmp.core.utils

import com.sixflags.kmp.core.utils.Platform.IOS

actual object PlatformUtils {
    actual fun getPlatform(): Platform = IOS
}
