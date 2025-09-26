import utils.libs

plugins {
    `kmm-core-module-config`
}

android {
    namespace = "com.sixflags.kmp.core.test"
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":kmp:core"))
            implementation(project(":kmp:core-api"))
            implementation(project(":kmp:core-domain"))
            implementation(project(":kmp:core-db"))
            implementation(libs.koin.test)
            implementation(libs.coroutines.test)
            implementation(libs.kotlin.test)
            implementation(libs.kotlin.test.annotations)
            implementation(libs.korlibs.klock)
            implementation(libs.multiplatform.settings)
            implementation(libs.multiplatform.settings.test)
        }

        androidMain.dependencies {
            implementation(libs.sqldelight.jvm.driver)
        }
    }
}
