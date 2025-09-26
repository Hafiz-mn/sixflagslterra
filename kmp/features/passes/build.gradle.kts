plugins {
    `kmm-feature-module-config`
    id("kotlinx-serialization")
}

android {
    namespace = "com.sixflags.kmp.passes"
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
