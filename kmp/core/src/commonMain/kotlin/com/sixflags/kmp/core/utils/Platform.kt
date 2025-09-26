package com.sixflags.kmp.core.utils

enum class Platform {
    ANDROID,
    IOS,
}

expect object PlatformUtils {
    fun getPlatform(): Platform
}
