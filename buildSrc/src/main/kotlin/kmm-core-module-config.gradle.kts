@file:Suppress("UnstableApiUsage")

import utils.androidBaseConfig
import utils.detektConfig
import utils.libs
import utils.spotlessConfig

plugins {
    kotlin("multiplatform")
    id("com.android.library")
    id("com.diffplug.spotless")
    id("io.gitlab.arturbosch.detekt")
    id("app.cash.sqldelight")
}

spotlessConfig()
detektConfig()

kotlin {

    androidTarget()
    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64(),
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "SixFlagsKMM"
            isStatic = true
        }
    }

    applyDefaultHierarchyTemplate()

    sourceSets {
        commonMain.dependencies {
            implementation(libs.koin.core)
            implementation(libs.coroutines.core)
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlin.test.junit)
            implementation(libs.kotlin.test.annotations)
            implementation(libs.coroutines.test)
            implementation(libs.kotest.assertions)
            implementation(libs.koin.test)
        }

        getByName("androidUnitTest").dependencies {
            implementation(libs.turbine)
        }
    }

    // Required in order to force version of kotlin-test-junit across dependencies
    dependencies {
        implementation(libs.kotlin.test.junit) {
            version {
                strictly(libs.kotlin.test.junit.get().version.toString())
            }
        }
    }
}

androidBaseConfig()

android {
    buildTypes {
        getByName("snapshot"){
            matchingFallbacks.addAll(listOf("release"))
        }
        getByName("production"){
            matchingFallbacks.addAll(listOf("release"))
        }
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    detektPlugins(libs.detekt.formatter)
}
