import utils.libs

plugins {
    `android-module-config`
}

android {
    namespace = "com.sixflags.android.home"
}

dependencies {
    implementation(project(":kmp:shared"))
    implementation(project(":android:core-ui"))

    implementation(libs.koin.core)
    implementation(libs.koin.compose)
    implementation(libs.compose.navigation)
    implementation(libs.google.maps)
    implementation(libs.android.gms.playServicesMaps)
    implementation(libs.accompanist.permissions)
}
