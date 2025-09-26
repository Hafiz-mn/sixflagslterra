plugins {
    `kmm-feature-module-config`
    id("kotlinx-serialization")
}

android {
    namespace = "com.sixflags.kmp.dining"
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":kmp:core-db"))
            implementation(libs.multiplatform.settings)
            implementation(libs.korlibs.klock)
        }
    }
}
