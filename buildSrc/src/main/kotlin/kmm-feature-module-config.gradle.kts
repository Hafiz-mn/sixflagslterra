@file:Suppress("UnstableApiUsage")

import utils.androidBaseConfig
import utils.detektConfig
import utils.enableJacocoReports
import utils.libs
import utils.spotlessConfig

plugins {
    kotlin("multiplatform")
    id("com.android.library")
    id("com.diffplug.spotless")
    id("io.gitlab.arturbosch.detekt")
    id("app.cash.sqldelight")
    jacoco
}

enableJacocoReports(instruction = 80.0, branch = 80.0)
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

            implementation(project(":kmp:core"))
            implementation(project(":kmp:core-api"))
            implementation(project(":kmp:core-domain"))
            implementation(project(":kmp:core-ui"))
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlin.test.junit)
            implementation(libs.kotlin.test.annotations)
            implementation(libs.coroutines.test)
            implementation(libs.kotest.assertions)
            implementation(libs.koin.test)

            implementation(project(":kmp:core"))
            implementation(project(":kmp:core-ui"))
            implementation(project(":kmp:core-test"))
        }

        getByName("androidUnitTest").dependencies {
            implementation(libs.turbine)

            implementation(project(":kmp:core"))
            implementation(project(":kmp:core-ui"))
            implementation(project(":kmp:core-test"))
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
