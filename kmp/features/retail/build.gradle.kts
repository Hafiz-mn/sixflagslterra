plugins {
    `kmm-feature-module-config`
    id("kotlinx-serialization")
}

android {
    namespace = "com.sixflags.kmp.retail"
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.multiplatform.settings)
            implementation(libs.korlibs.klock)
        }
    }
}
