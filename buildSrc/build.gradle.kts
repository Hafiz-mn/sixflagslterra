plugins {
    `kotlin-dsl`
    `kotlin-dsl-precompiled-script-plugins`
    id("com.diffplug.spotless") version libs.versions.plugin.spotless.get().toString()
}

repositories {
    google()
    mavenCentral()
    gradlePluginPortal()
}

spotless {
    kotlinGradle {
        ktlint(libs.versions.spotless.ktlint.get())
            .editorConfigOverride(
                mapOf(
                    "disabled_rules" to "filename",
                    "ij_kotlin_allow_trailing_comma_on_call_site" to "true",
                    "ij_kotlin_allow_trailing_comma" to "true",
                ),
            )
        target("*.gradle.kts")
    }
}

dependencies {
    implementation(files(libs.javaClass.superclass.protectionDomain.codeSource.location))
    implementation(libs.kotlin.gradle)
    implementation(libs.android.gradle)
    implementation(libs.jacoco.core)
    implementation(libs.detekt.plugin)
    implementation(libs.apache.csv)
    implementation(libs.jsoup)
    implementation(libs.google.playServices)
    implementation(libs.firebase.crashlytics.gradle)

    implementation(plugin(id = "com.diffplug.spotless", version = libs.versions.plugin.spotless.get()))
    implementation(plugin(id = "app.cash.sqldelight", version = libs.versions.sqlDelight.get()))
}

// https://docs.gradle.org/current/userguide/plugins.html?_ga=2.189164651.1386885244.1660553312-166908490.1647955116#sec:plugin_markers
fun plugin(
    id: String,
    version: String,
): String {
    return "$id:$id.gradle.plugin:$version"
}
