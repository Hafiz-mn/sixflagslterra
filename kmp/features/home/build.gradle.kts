plugins {
    `kmm-feature-module-config`
    id("kotlinx-serialization")
}

android {
    namespace = "com.sixflags.kmp.home"
}
dependencies {
    implementation(project(mapOf("path" to ":kmp:features:passes")))
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":kmp:core-db"))
            implementation(libs.korlibs.klock)
            implementation(libs.multiplatform.settings)
        }

        commonTest.dependencies {
            implementation(libs.multiplatform.settings.test)
        }

        getByName("androidUnitTest").dependencies {
            implementation(libs.sqldelight.jvm.driver)
        }
    }
}
