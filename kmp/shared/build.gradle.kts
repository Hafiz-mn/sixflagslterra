import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING
import org.jetbrains.kotlin.gradle.plugin.mpp.NativeBuildType
import utils.getLocalProperties

plugins {
    `kmm-core-module-config`
    kotlin("native.cocoapods")
    id("kotlinx-serialization")
    id("com.codingfeline.buildkonfig")
    id("co.touchlab.crashkios.crashlyticslink") version "0.8.6"
}

android {
    namespace = "com.sixflags.kmp.shared"

    defaultConfig {
        consumerProguardFile("consumer-rules.pro")
    }
}

kotlin {
    sourceSets["commonMain"].dependencies {
        implementation(libs.multiplatform.settings)

        implementation(project(":kmp:core"))
        implementation(project(":kmp:core-api"))
        implementation(project(":kmp:core-domain"))
        implementation(project(":kmp:core-db"))
        api(project(":kmp:core-ui"))
        api(project(":kmp:features:landing"))
        api(project(":kmp:features:home"))
        api(project(":kmp:features:passes"))
        api(project(":kmp:features:map"))
        api(project(":kmp:features:dining"))
        api(project(":kmp:features:retail"))
        api(project(":kmp:features:ride"))
        api(project(":kmp:features:event"))
        api(project(":kmp:features:show"))
        api(project(":kmp:features:gaming"))
    }

    sourceSets["androidMain"].dependencies {
        implementation(libs.ktor.client.andorid)
        implementation(libs.androidx.security)
        implementation(libs.ktor.client.okhttp)
        implementation(libs.quantum.metric.android)
    }
    sourceSets["iosMain"].dependencies {
        implementation(libs.ktor.client.darwin)
    }

    cocoapods {
        name = "SixFlagsKMM"
        version = "1.0"
        podfile = project.file("../../ios/Podfile")
        summary = "KMM Shared module for Six Flags Mobile app"
        homepage = "https://github.com/Fueled/sixflags-kmm"
        ios.deploymentTarget = "14.0"
        framework {
            baseName = "SixFlagsKMM"
            linkerOpts += "-ld64"
            linkerOpts += "-ObjC"
            isStatic = true
            transitiveExport = true
            export(project(":kmp:core-ui"))
            export(project(":kmp:features:landing"))
            export(project(":kmp:features:home"))
            export(project(":kmp:features:passes"))
            export(project(":kmp:features:map"))
            export(project(":kmp:features:dining"))
            export(project(":kmp:features:retail"))
            export(project(":kmp:features:ride"))
            export(project(":kmp:features:event"))
            export(project(":kmp:features:show"))
            export(project(":kmp:features:gaming"))
        }

        xcodeConfigurationToNativeBuildType["Debug"] = NativeBuildType.DEBUG
        xcodeConfigurationToNativeBuildType["Snapshot"] = NativeBuildType.DEBUG
        xcodeConfigurationToNativeBuildType["Release"] = NativeBuildType.RELEASE
        xcodeConfigurationToNativeBuildType["Production"] = NativeBuildType.RELEASE
    }
}

val localProps = getLocalProperties()

buildkonfig {
    packageName = "com.sixflags.kmp.shared"
    objectName = "SixFlagsBuildConfig"

    defaultConfigs {
        buildConfigField(
            type = STRING,
            name = "BUILD_CONFIGURATION",
            value = System.getenv("BUILD_CONFIGURATION") ?: "Debug",
        )
    }
}
