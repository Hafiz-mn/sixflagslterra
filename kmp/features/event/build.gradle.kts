plugins {
    `kmm-feature-module-config`
    id("kotlinx-serialization")
}

android {
    namespace = "com.sixflags.kmp.event"
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.korlibs.klock)
        }
    }
}
