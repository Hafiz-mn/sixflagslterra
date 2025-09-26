plugins {
    application
    kotlin("jvm")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    implementation(libs.squareup.kotlin.poet)
}

application {
    mainClass.set("com.sixflags.kmp.build.tools.PreBuildKt")
}
