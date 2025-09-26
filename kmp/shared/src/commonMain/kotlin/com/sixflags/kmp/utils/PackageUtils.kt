package com.sixflags.kmp.utils

import com.sixflags.kmp.shared.SixFlagsBuildConfig.BUILD_CONFIGURATION

object PackageUtils {

    fun getAndroidPackageName(): String {
        return when (BUILD_CONFIGURATION) {
            "Production" -> "com.sixflags.android"
            "Snapshot" -> "com.sixflags.android.snapshot"
            else -> "com.sixflags.android.debug"
        }
    }

    fun getIosBundleId(): String {
        return when (BUILD_CONFIGURATION) {
            "Production" -> "com.sixflags.ios"
            "Release" -> "com.sixflags.ios-dev"
            else -> "com.sixflags.ios.dev"
        }
    }

    fun getIosAppStoreId(): String = "988953433"
}
