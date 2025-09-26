plugins {
    `kmm-core-module-config`
    id("kotlinx-serialization")
}

android {
    namespace = "com.sixflags.kmp.core.db"
    buildTypes {
        getByName("snapshot"){
            matchingFallbacks.addAll(listOf("release"))
        }
        getByName("production"){
            matchingFallbacks.addAll(listOf("release"))
        }
    }

}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":kmp:core"))
            implementation(project(":kmp:core-api"))
            implementation(libs.sqldelight.runtime)
            implementation(libs.korlibs.klock)
            api(libs.sqldelight.flow.ext)
            api(libs.sqldelight.primitive.adapters)
        }

        androidMain.dependencies {
            implementation(libs.sqldelight.android.driver)
        }

        iosMain.dependencies {
            implementation(libs.sqldelight.native.driver)
        }
    }
}

sqldelight {
    databases {
        create("SixFlagsDb") {
            packageName.set("com.sixflags.kmp.core.db")
        }
    }
}
