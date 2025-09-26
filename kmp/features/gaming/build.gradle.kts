plugins {
    `kmm-feature-module-config`
    id("kotlinx-serialization")
}

android {
    namespace = "com.sixflags.kmp.gaming"
}

kotlin {

    sourceSets {
        commonMain.dependencies {
            implementation(project(":kmp:core-db"))
            implementation(libs.korlibs.klock)
        }

        commonTest.dependencies {
            implementation(libs.multiplatform.settings)
            implementation(libs.multiplatform.settings.test)
        }
    }
}
