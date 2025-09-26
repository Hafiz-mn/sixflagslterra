@file:Suppress("UnstableApiUsage")

import android.Android
import utils.configureBuild
import utils.detektConfig
import utils.enableComposeCompilerReport
import utils.libs
import utils.spotlessConfig

plugins {
    id("com.android.application")
    kotlin("android")
    id("com.diffplug.spotless")
    id("io.gitlab.arturbosch.detekt")
}

spotlessConfig()
detektConfig()
enableComposeCompilerReport()

android {
    compileSdk = libs.versions.android.compile.get().toInt()
    defaultConfig {
        applicationId = "com.sixflags.android"
        minSdk = libs.versions.android.min.get().toInt()
        targetSdk = libs.versions.android.target.get().toInt()
        versionCode = System.getenv("FUELED_BUILD_NUMBER")?.toInt() ?: 1
        versionName = System.getenv("BUILD_VERSION_NAME") ?: "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    with(Android.BuildConfig) {
        signingConfigs {
            SigningConfigurations.forEach { config ->
                maybeCreate(config.name)
                getByName(config.name) {
                    storeFile = File(rootDir, config.storeFilePath)
                    storePassword = config.storePass
                    keyAlias = config.keyAlias
                    keyPassword = config.keyPass
                }
            }
        }
        buildTypes {
            BuildConfigurations.forEach { buildConfig ->
                maybeCreate(buildConfig.buildType.keyName)
                getByName(buildConfig.buildType.keyName) {
                    val signingConfig = signingConfigs.getByName(buildConfig.signingConfigName)
                    val proguardFile = getDefaultProguardFile(buildConfig.proguardFiles.first())
                    configureBuild(buildConfig, signingConfig, proguardFile)
                }
            }
        }
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = libs.versions.compose.compiler.get()
    }
}

dependencies {
    coreLibraryDesugaring(libs.desugar)
    detektPlugins(libs.detekt.formatter)
}
