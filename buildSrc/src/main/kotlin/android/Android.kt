package android

import android.AndroidBuildType.DEBUG
import android.AndroidBuildType.PRODUCTION
import android.AndroidBuildType.RELEASE
import android.AndroidBuildType.SNAPSHOT
import java.io.File
import java.util.Properties

object Android {
    object BuildConfig {
        val BuildConfigurations = getBuildConfigs()
        val SigningConfigurations = getSigningConfigs()
    }
}

private fun getBuildConfigs() = listOf(
    AndroidBuildConfiguration(
        buildType = DEBUG,
        isMinifyEnabled = false,
        isShrinkResources = false,
        isDebuggable = true,
        applicationIdSuffix = ".${DEBUG.keyName}",
        signingConfigName = DEBUG.keyName,
        proguardFiles = arrayOf(
            "proguard-android-optimize.txt",
            "proguard-android.txt",
            "proguard-rules.pro",
        ),
    ),
    AndroidBuildConfiguration(
        buildType = SNAPSHOT,
        isMinifyEnabled = true,
        isShrinkResources = true,
        isDebuggable = true,
        applicationIdSuffix = ".${SNAPSHOT.keyName}",
        signingConfigName = RELEASE.keyName,
        proguardFiles = arrayOf(
            "proguard-android-optimize.txt",
            "proguard-android.txt",
            "proguard-rules.pro",
        ),
    ),
    AndroidBuildConfiguration(
        buildType = RELEASE,
        isMinifyEnabled = true,
        isShrinkResources = true,
        isDebuggable = true,
        applicationIdSuffix = null,
        signingConfigName = RELEASE.keyName,
        proguardFiles = arrayOf(
            "proguard-android-optimize.txt",
            "proguard-android.txt",
            "proguard-rules.pro",
        ),
    ),
    AndroidBuildConfiguration(
        buildType = PRODUCTION,
        isMinifyEnabled = true,
        isShrinkResources = true,
        isDebuggable = false,
        applicationIdSuffix = null,
        signingConfigName = RELEASE.keyName,
        proguardFiles = arrayOf(
            "proguard-android-optimize.txt",
            "proguard-android.txt",
            "proguard-rules.pro",
        ),
    ),
)

fun getLocalProperties(): Properties {
    val localProps = Properties()
    val propertyFile = File("local.properties")
    if (propertyFile.exists()) {
        localProps.load(propertyFile.inputStream())
    }
    return localProps
}


private fun getSigningConfigs(): List<AndroidSigningConfig> {
    val localProps = getLocalProperties()
    return listOf(
        AndroidSigningConfig(
            name = RELEASE.keyName,
            storeFilePath = "android/signing/release.keystore",
            storePass = System.getenv("STORE_PASS")
                ?: (localProps["SIGNING_PASS_PROD"] as? String).orEmpty(),
            keyAlias = System.getenv("KEY_ALIAS")
                ?: (localProps["KEY_ALIAS_PROD"] as? String).orEmpty(),
            keyPass = System.getenv("KEY_PASS")
                ?: (localProps["SIGNING_PASS_PROD"] as? String).orEmpty(),
        ),
        AndroidSigningConfig(
            name = DEBUG.keyName,
            storeFilePath = "android/signing/debug.keystore",
            storePass = System.getenv("STORE_PASS") ?: "android",
            keyAlias = System.getenv("KEY_ALIAS") ?: "androiddebugkey",
            keyPass = System.getenv("KEY_PASS") ?: "android",
        ),
    )
}
