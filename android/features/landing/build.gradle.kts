import utils.libs

plugins {
    `android-module-config`
}

android {
    namespace = "com.sixflags.android.features.auth"
}

dependencies {
    implementation(project(":kmp:shared"))
    implementation(project(":android:core-ui"))
    implementation(project(":android:features:home"))

    implementation(libs.koin.core)
    implementation(libs.koin.compose)
    implementation(libs.compose.navigation)
    implementation(libs.accompanist.permissions)

    implementation(libs.lottie.compose)

    implementation(libs.android.app.update)
    implementation(libs.android.app.update.ktx)
}
