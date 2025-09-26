plugins {
    `kmm-feature-module-config`
    id("kotlinx-serialization")
}

android {
    namespace = "com.sixflags.kmp.ride"
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":kmp:core-db"))
        }
    }
}
