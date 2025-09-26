plugins {
    `kmm-core-module-config`
    id("kotlinx-serialization")
}

android {
    namespace = "com.sixflags.kmp.core.ui"

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = libs.versions.compose.compiler.get()
    }
}
dependencies {
    testImplementation(project(mapOf("path" to ":kmp:core-test")))
}

kotlin {

    sourceSets {
        commonMain.dependencies {
            implementation(project(":kmp:core"))
            implementation(project(":kmp:core-domain"))
            implementation(project(":kmp:core-api"))
            implementation(project(":kmp:core-db"))
            implementation(libs.korlibs.klock)
        }

        androidMain.dependencies {
            implementation(libs.androidx.activity)
            implementation(libs.androidx.fragment)
            implementation(libs.koin.compose)
            api(libs.compose.runtime)
            api(libs.lifecycle.viewmodel.ktx)
            // Keep as transitive so that each feature module can access the shared crashlytics wrapper
            api(libs.touchlab.crashkios) // Todo: Moved for iOS crash due to Touchlab lib; Fix ASAP
        }

    }
}
