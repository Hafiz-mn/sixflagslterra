package utils

import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

/**
 * Returns the appropriate [KotlinNativeTarget] depending on the platform building and running
 * the project. This is a resolution for iOS simulators which run iosX64 where as modern
 * devices run iosArm64
 */
fun KotlinMultiplatformExtension.iosTarget(targetName: String = "ios"): KotlinNativeTarget {
    return when {
        System.getenv("SDK_NAME")?.startsWith("iphoneos") == true -> iosArm64(targetName)
        System.getenv("NATIVE_ARCH")?.startsWith("arm") == true -> iosSimulatorArm64(targetName)
        else -> iosX64(targetName)
    }
}
