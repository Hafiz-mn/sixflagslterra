import utils.libs

plugins {
    `android-module-config`
    id("kotlin-parcelize")
}

android {
    namespace = "com.sixflags.android.core.ui"
}

dependencies {
    implementation(project(":kmp:shared"))
    implementation(libs.lifecycle.runtime.ktx)
    implementation(libs.android.gms.playServices)
    implementation(libs.compose.navigation)
    implementation(libs.koin.core)
    implementation(libs.koin.compose)

    api(libs.androidx.constraintlayout)

    api(libs.compose.ui)
    api(libs.compose.material)
    api(libs.compose.tooling.preview)
    debugApi(libs.compose.tooling)

    api(libs.accompanist.uicontroller)
    api(libs.coil)
    api(libs.coil.compose)

    api(libs.lottie.compose)

    implementation(libs.androidx.browser)

    implementation(libs.braintree.dropin)

    implementation(libs.accompanist.permissions)
    implementation(libs.okhttp)

    api(platform(libs.firebase.bom))
    api(libs.firebase.messaging)
    api(libs.firebase.analytics)
    api(libs.firebase.dynamic.links)
    api(libs.firebase.config)
    api(libs.firebase.crashlytics)
    implementation(libs.quantum.metric.android)
    implementation(libs.google.zxing.core)
}
