import utils.enableJacocoReports

plugins {
    `kmm-core-module-config`
    id("kotlinx-serialization")
    jacoco
}

enableJacocoReports(instruction = 80.0, branch = 80.0)

android {
    namespace = "com.sixflags.kmp.core.domain"
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":kmp:core"))
            implementation(project(":kmp:core-api"))
            implementation(project(":kmp:core-db"))
            implementation(libs.korlibs.klock)
        }
    }
}
