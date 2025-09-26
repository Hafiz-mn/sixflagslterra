package utils

import android.AndroidBuildConfiguration
import com.android.build.api.dsl.ApkSigningConfig
import com.android.build.api.dsl.ApplicationBuildType
import com.android.build.api.dsl.BuildType
import com.android.build.api.dsl.LibraryBuildType
import com.android.build.gradle.ProguardFiles.getDefaultProguardFile
import java.io.File

fun BuildType.configureBuild(
    buildConfig: AndroidBuildConfiguration,
    signingConfig: ApkSigningConfig,
    proguardFile: File,
) {
    isMinifyEnabled = buildConfig.isMinifyEnabled
    isShrinkResources = buildConfig.isShrinkResources
    if (this is ApplicationBuildType) {
        isDebuggable = buildConfig.isDebuggable
        if (buildConfig.applicationIdSuffix != null) {
            applicationIdSuffix = buildConfig.applicationIdSuffix
        }
        this.signingConfig = signingConfig
        proguardFile(proguardFile)
    }
}
