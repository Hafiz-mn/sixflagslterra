package utils

import android.Android
import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.kotlin.dsl.getByType

fun Project.androidBaseConfig() {
    val androidExtension = extensions.getByType<LibraryExtension>()
    androidExtension.apply {
        compileSdk = libs.versions.android.compile.get().toInt()

        defaultConfig {
            minSdk = libs.versions.android.min.get().toInt()
        }

        buildTypes {
            Android.BuildConfig.BuildConfigurations.forEach { buildConfig ->
                maybeCreate(buildConfig.buildType.keyName)
            }
        }

        compileOptions {
            sourceCompatibility = JavaVersion.VERSION_17
            targetCompatibility = JavaVersion.VERSION_17
        }
    }
}
