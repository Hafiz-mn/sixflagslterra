@file:Suppress("UnstableApiUsage")

import com.android.build.api.dsl.LibraryExtension
import utils.androidBaseConfig
import utils.spotlessConfig
import utils.libs
import utils.detektConfig
import utils.enableComposeCompilerReport

plugins {
    id("com.android.library")
    kotlin("android")
    id("com.diffplug.spotless")
    id("io.gitlab.arturbosch.detekt")
}

spotlessConfig()
detektConfig()
androidBaseConfig()
enableComposeCompilerReport()

android {
    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = libs.versions.compose.compiler.get()
    }

    buildTypes {
        getByName("snapshot"){
            matchingFallbacks.addAll(listOf("release"))
        }
        getByName("production"){
            matchingFallbacks.addAll(listOf("release"))
        }
    }
}

dependencies {
    detektPlugins(libs.detekt.formatter)
}
