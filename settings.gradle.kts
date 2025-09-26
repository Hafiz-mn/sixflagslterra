enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("com.gradle.enterprise") version "3.4.1"
}

buildCache {
    local {
        isEnabled = true
        directory = File(rootDir, "build-cache")
        removeUnusedEntriesAfterDays = 30
    }
    remote(HttpBuildCache::class) {
        isEnabled = false
    }
}

rootProject.name = "sixflags-kmm"
include(
    ":android:app",
    ":android:quantum-metric",
    ":android:core-ui",
    ":android:features:landing",
    ":android:features:home",
    ":android:features:passes",
    ":android:features:map",
    ":android:features:dining",
    ":android:features:retail",
    ":android:features:ride",
    ":android:features:event",
    ":android:features:show",
    ":android:features:gaming",
)
include(
    ":kmp:build-tools",
    ":kmp:core",
    ":kmp:core-api",
    ":kmp:core-domain",
    ":kmp:core-db",
    ":kmp:core-ui",
    ":kmp:core-test",
    ":kmp:features:landing",
    ":kmp:features:home",
    ":kmp:features:passes",
    ":kmp:features:map",
    ":kmp:features:dining",
    ":kmp:features:retail",
    ":kmp:features:ride",
    ":kmp:features:event",
    ":kmp:features:show",
    ":kmp:features:gaming",
    ":kmp:shared",
)
